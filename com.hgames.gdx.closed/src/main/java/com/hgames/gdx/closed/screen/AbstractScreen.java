package com.hgames.gdx.closed.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics.DisplayMode;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.achievements.Achievement.AchievementDifficulty;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.messages.IMessages;
import com.hgames.core.messages.Language;
import com.hgames.core.messages.english.EnglishMessages;
import com.hgames.core.persistent.HProperties;
import com.hgames.core.persistent.HPropertiesKeys;
import com.hgames.core.title.HTitle;
import com.hgames.gdx.closed.HPanelBuilder;
import com.hgames.gdx.closed.HPoolImpl;
import com.hgames.gdx.closed.IPlatformDependent;
import com.hgames.gdx.closed.PlatformDependent;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.IColorCenter;
import squidpony.squidgrid.gui.gdx.AbstractSquidScreen;
import squidpony.squidgrid.gui.gdx.IPanelBuilder;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 * 
 * @param <T>
 *            The type of colors
 */
public abstract class AbstractScreen<I extends ILevelIdentifier, T extends Color> extends AbstractSquidScreen<T> {

	protected final Global global;
	protected final Color marginColor;

	protected IMessages msgs;
	private final HAssetManager assetManager;
	private final HColorCenter<T> hcc;

	private final IPlatformDependent<I> ipd;

	public AbstractScreen(ScreenInput<I, T> si) {
		super(si.toSquidScreenInput());
		this.ipd = si.ipd;
		this.assetManager = si.assetManager;
		this.marginColor = getMarginColor(colorCenter);
		this.hcc = si.colorCenter;
		this.msgs = buildMessages(PlatformDependent.getPreferredLanguage(ipd.getProperties()),
				ipd.getTitle().useBriefMessages());
		this.global = new Global(new HPoolImpl(), ipd.newRNG(ipd.getCommandLineSeed()));
	}

	public AbstractScreen(ScreenInput<I, T> si, IMessages msgs, Global global) {
		super(si.toSquidScreenInput());
		this.ipd = si.ipd;
		this.assetManager = si.assetManager;
		this.marginColor = getMarginColor(colorCenter);
		this.hcc = si.colorCenter;
		this.msgs = msgs;
		this.global = global;
	}

	public final IMessages buildMessages(Language language, boolean brief) {
		/* Warning: this method is called from the constructor */
		IMessages messages = null;
		final IMessages briefs = assetManager.getBriefMessages(language);
		switch (language) {
		case ENGLISH:
			messages = brief ? briefs : new EnglishMessages(briefs);
			break;
		}
		if (messages == null) {
			Global.errLog(Tags.MESSAGES, "Unhandled language: " + language + ". Defaulting to English.");
			return buildMessages(Language.ENGLISH, brief);
		} else
			return messages;
	}

	public final HAssetManager getAssetManager() {
		return assetManager;
	}

	public final HColorCenter<T> getColorCenter() {
		return hcc;
	}

	public final IPlatformDependent<I> getIPlatformDependent() {
		return ipd;
	}

	@Override
	public final/* @Nullable */AbstractScreen<I, T> getNext() {
		if (!disposed)
			clearScreen();
		/* else done in super.dispose() */
		return resized ? getNextAfterResize() : getNext0();
	}

	@Override
	public final HPanelBuilder getPanelBuilder() {
		return (HPanelBuilder) ipb;
	}

	public final ScreenSizeManager getScreenSizeManager() {
		return sizeManager;
	}

	public final HTitle<I> getTitle() {
		return ipd.getTitle();
	}

	/**
	 * @param delta
	 *            the time span between the current frame and the last frame in
	 *            seconds. Might be smoothed over n frames.
	 */
	@Override
	public abstract void render(float delta);

	public final void setCellSize(int cellSize) {
		this.sizeManager = new ScreenSizeManager(sizeManager.screenWidth, sizeManager.screenHeight, cellSize, cellSize);
		sizeManager.log();
	}

	public final void setMessages(Language language) {
		this.msgs = buildMessages(language, ipd.getTitle().useBriefMessages());
	}

	/**
	 * Method to call when fullscreen toggle has been requested. Makes sense only on
	 * desktop.
	 */
	public final void toggleFullScreen() {
		Global.infoLog(Tags.SCREEN, "Receiving F11 request");
		switch (Gdx.app.getType()) {
		case Android:
		case Applet:
		case HeadlessDesktop:
		case WebGL:
		case iOS:
			return;
		case Desktop: {
			if (Gdx.graphics.isFullscreen())
				switchToWindowedMode();
			else
				switchToFullScreen();
			return;
		}
		}
		throw Utils.newUnmatchedISE(Gdx.app.getType());
	}

	public final ScreenInput<I, T> toScreenInput() {
		return new ScreenInput<I, T>(ipd, assetManager, sizeManager.toScreenSize(), sizeManager.cellWidth, hcc, ipb);
	}

	/**
	 * This method must be called after having stored a preferred cell size
	 * 
	 * @return The cell size. Normally taken from the preferences, because it must
	 *         have been written already, but allows a fallback method just in case.
	 */
	protected int getCellSize() {
		final HPanelBuilder hpb = getPanelBuilder();
		final IPlatformDependent<I> platDep = getIPlatformDependent();
		final HProperties props = platDep.getProperties();
		int cellSizeNow = PlatformDependent.getDesiredCellSize(props);
		if (cellSizeNow < 0) {
			assert false;
			return (hpb.getSmallestCellSize() + hpb.getLargestCellSize()) / 2;
		} else
			return cellSizeNow;
	}

	protected abstract/* @Nullable */AbstractScreen<I, T> getNext0();

	protected abstract AbstractScreen<I, T> getNextAfterResize();

	protected final BitmapFont getSubTitleFont() {
		final HAssetManager ham = getAssetManager();
		final ScreenSizeManager szm = getScreenSizeManager();
		return ham.getSerifFont((szm.cellWidth * 4) / 3, false);
	}

	protected final BitmapFont getTextFont() {
		final HAssetManager ham = getAssetManager();
		final ScreenSizeManager szm = getScreenSizeManager();
		return ham.getSerifFont(szm.cellWidth, true);
	}

	protected final Color getTitleColor() {
		return AchievementsScreen.toColor(getColorCenter(), AchievementDifficulty.GOLD);
	}

	protected final BitmapFont getTitleFont() {
		final HAssetManager ham = getAssetManager();
		final ScreenSizeManager szm = getScreenSizeManager();
		return ham.getSerifFont((szm.cellWidth * 3) / 2, false);
	}

	private void switchToFullScreen() {
		final IPlatformDependent<?> ipd_ = getIPlatformDependent();
		final HProperties prefs = ipd_.getProperties();
		/* Save size of windowed mode */
		final DisplayMode dm = Gdx.graphics.getDisplayMode();
		prefs.setProperty(HPropertiesKeys.PREFERRED_WINDOW_WIDTH, String.valueOf(dm.width));
		prefs.setProperty(HPropertiesKeys.PREFERRED_WINDOW_HEIGHT, String.valueOf(dm.height));
		/* Record that fullscreen is preferred */
		prefs.setProperty(HPropertiesKeys.PREFER_FULLSCREEN, String.valueOf(true));
		ipd_.writePreferences(prefs);
		final boolean set = Gdx.graphics.setFullscreenMode(dm);
		Global.infoLog(Tags.SCREEN, (set ? "Switched" : "Could not switch") + " display mode " + dm.width + "x"
				+ dm.height + " to fullscreen");
	}

	private void switchToWindowedMode() {
		final IPlatformDependent<?> ipd_ = getIPlatformDependent();
		final HProperties prefs = ipd_.getProperties();
		final DisplayMode dm = Gdx.graphics.getDisplayMode();
		final int width = PlatformDependent.getPreferredSize(prefs, true);
		final int height = PlatformDependent.getPreferredSize(prefs, false);
		final int finalw = width != -1 && width <= dm.width ? width : width / 2;
		final int finalh = height != -1 && height <= dm.height ? height : height / 2;
		final boolean set = Gdx.graphics.setWindowedMode(finalw, finalh);
		if (finalw == width && finalh == height)
			Global.infoLog(Tags.SCREEN,
					(set ? "Switched" : "Could not switch") + " to stored windowed mode: " + width + "x" + height);
		else
			Global.infoLog(Tags.SCREEN,
					(set ? "Switched" : "Could not switch") + " to halfscreen mode: " + finalw + "x" + finalh);
		if (set) {
			assert prefs != null;
			/* Record that fullscreen is not preferred */
			prefs.setProperty(HPropertiesKeys.PREFER_FULLSCREEN, String.valueOf(false));
			ipd_.writePreferences(prefs);
		}
	}

	protected static boolean isBackKeycode(int keycode) {
		return keycode == Keys.ESCAPE || keycode == Keys.BACKSPACE;
	}

	private static <T> T getMarginColor(IColorCenter<T> colorCenter) {
		return colorCenter.get(30, 30, 30);
	}

	/**
	 * A dumb container holding the state to build an {@link AbstractScreen}.
	 * 
	 * @author smelC
	 */
	public static class ScreenInput<I extends ILevelIdentifier, T> {

		public final HAssetManager assetManager;
		public final HColorCenter<T> colorCenter;

		public final IPanelBuilder hpb;
		public final IPlatformDependent<I> ipd;

		public final int mapCellSize;
		public final Coord screenSize;

		public ScreenInput(IPlatformDependent<I> ipd, HAssetManager assetManager, Coord screenSize, int mapCellSize,
				HColorCenter<T> colorCenter, IPanelBuilder hpb) {
			this.ipd = ipd;
			this.assetManager = assetManager;
			this.screenSize = screenSize;
			this.mapCellSize = mapCellSize;
			this.colorCenter = colorCenter;
			this.hpb = hpb;
		}

		protected SquidScreenInput<T> toSquidScreenInput() {
			return new SquidScreenInput<T>(toScreenSizeManager(), colorCenter, hpb);
		}

		private ScreenSizeManager toScreenSizeManager() {
			return new ScreenSizeManager(screenSize.x, screenSize.y, mapCellSize, mapCellSize);
		}
	}
}
