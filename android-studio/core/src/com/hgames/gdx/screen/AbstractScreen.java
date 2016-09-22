package com.hgames.gdx.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics.DisplayMode;
import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.HAssetManager;
import com.hgames.gdx.HPanelBuilder;
import com.hgames.gdx.HPoolImpl;
import com.hgames.gdx.IPlatformDependent;
import com.hgames.gdx.PlatformDependent;
import com.hgames.shared.Global;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.persistent.HProperties;
import com.hgames.shared.persistent.HPropertiesKeys;

import squidpony.SquidTags;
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
public abstract class AbstractScreen<T extends Color> extends AbstractSquidScreen<T> {

	private final IPlatformDependent ipd;
	private final HAssetManager assetManager;

	protected final Global global;
	protected final Color marginColor;

	private final HColorCenter<T> hcc;

	public AbstractScreen(ScreenInput<T> si) {
		super(new SquidScreenInput<T>(
				new ScreenSizeManager(si.screenSize.x, si.screenSize.y, si.mapCellSize, si.mapCellSize),
				si.colorCenter, si.hpb));
		this.ipd = si.ipd;
		this.assetManager = si.assetManager;
		this.marginColor = colorCenter.get(30, 30, 30);
		this.hcc = si.colorCenter;
		this.global = new Global(new HPoolImpl(), PlatformDependent.getPreferredLanguage(ipd.getProperties()),
				ipd.newRNG());
	}

	public ScreenInput<T> toScreenInput() {
		return new ScreenInput<T>(ipd, assetManager, sizeManager.toScreenSize(), sizeManager.cellWidth, hcc,
				ipb);
	}

	public void setCellSize(int cellSize) {
		this.sizeManager = new ScreenSizeManager(sizeManager.screenWidth, sizeManager.screenHeight, cellSize,
				cellSize);
		sizeManager.log();
	}

	/**
	 * @param delta
	 *            the time span between the current frame and the last frame in
	 *            seconds. Might be smoothed over n frames.
	 */
	@Override
	public abstract void render(float delta);

	@Override
	public final/* @Nullable */AbstractScreen<T> getNext() {
		if (!disposed)
			clearScreen();
		/* else done in super.dispose() */
		return resized ? getNextAfterResize() : getNext0();
	}

	/**
	 * Method to call when fullscreen toggle has been requested. Makes sense
	 * only on desktop.
	 */
	public void toggleFullScreen() {
		Global.infoLog(SquidTags.SCREEN, "Receiving F11 request");
		switch (Gdx.app.getType()) {
		case Android:
		case Applet:
		case HeadlessDesktop:
		case WebGL:
		case iOS:
			return;
		case Desktop: {
			final DisplayMode dm = Gdx.graphics.getDesktopDisplayMode();
			if (Gdx.graphics.isFullscreen())
				switchToWindowedMode(dm);
			else
				switchToFullScreen(dm);
			return;
		}
		}
		throw Utils.newUnmatchedISE(Gdx.app.getType());
	}

	@Override
	public HPanelBuilder getPanelBuilder() {
		return (HPanelBuilder) ipb;
	}

	public HAssetManager getAssetManager() {
		return assetManager;
	}

	public HColorCenter<T> getColorCenter() {
		return hcc;
	}

	public IPlatformDependent getIPlatformDependent() {
		return ipd;
	}

	protected abstract/* @Nullable */AbstractScreen<T> getNext0();

	protected abstract AbstractScreen<T> getNextAfterResize();

	/**
	 * @param dm
	 *            The mode now.
	 */
	private void switchToFullScreen(DisplayMode dm) {
		final DisplayMode[] displayModes = Gdx.graphics.getDisplayModes();
		if (displayModes.length == 0) {
			Global.infoLog(SquidTags.SCREEN, "Cannot switch to fullscreen mode");
			return;
		}
		final IPlatformDependent ipd = getIPlatformDependent();
		final HProperties prefs = ipd.getProperties();
		/* Save size of windowed mode */
		prefs.setProperty(HPropertiesKeys.PREFERRED_WINDOW_WIDTH, String.valueOf(dm.width));
		prefs.setProperty(HPropertiesKeys.PREFERRED_WINDOW_HEIGHT, String.valueOf(dm.height));
		/* Record that fullscreen is preferred */
		prefs.setProperty(HPropertiesKeys.PREFER_FULLSCREEN, String.valueOf(true));
		ipd.writePreferences(prefs);
		final DisplayMode theOne = displayModes[0];
		final boolean set = Gdx.graphics.setDisplayMode(theOne.width, theOne.height, true);
		Global.infoLog(SquidTags.SCREEN, (set ? "Switched" : "Could not switch") + " to display mode: "
				+ theOne.width + "x" + theOne.height + " (fullscreen)");
	}

	/**
	 * @param dm
	 *            The mode now.
	 */
	private void switchToWindowedMode(DisplayMode dm) {
		final IPlatformDependent ipd = getIPlatformDependent();
		final HProperties prefs = ipd.getProperties();
		final int width = PlatformDependent.getPreferredSize(prefs, true);
		final int height = PlatformDependent.getPreferredSize(prefs, false);
		final int finalw = width != -1 && width <= dm.width ? width : width / 2;
		final int finalh = height != -1 && height <= dm.height ? height : height / 2;
		final boolean set = Gdx.graphics.setDisplayMode(finalw, finalh, false);
		if (finalw == width && finalh == height)
			Global.infoLog(SquidTags.SCREEN, (set ? "Switched" : "Could not switch")
					+ " to stored windowed mode: " + width + "x" + height);
		else
			Global.infoLog(SquidTags.SCREEN, (set ? "Switched" : "Could not switch") + " to halfscreen mode: "
					+ finalw + "x" + finalh);
		if (set) {
			assert prefs != null;
			/* Record that fullscreen is not preferred */
			prefs.setProperty(HPropertiesKeys.PREFER_FULLSCREEN, String.valueOf(false));
			ipd.writePreferences(prefs);
		}
	}

	/**
	 * A dumb container holding the state to build an {@link AbstractScreen}.
	 * 
	 * @author smelC
	 */
	public static class ScreenInput<T> {

		public final IPlatformDependent ipd;
		public final HAssetManager assetManager;

		public final Coord screenSize;
		public final int mapCellSize;

		public final HColorCenter<T> colorCenter;
		public final IPanelBuilder hpb;

		public ScreenInput(IPlatformDependent ipd, HAssetManager assetManager, Coord screenSize,
				int mapCellSize, HColorCenter<T> colorCenter, IPanelBuilder hpb) {
			this.ipd = ipd;
			this.assetManager = assetManager;
			this.screenSize = screenSize;
			this.mapCellSize = mapCellSize;
			this.colorCenter = colorCenter;
			this.hpb = hpb;
		}

	}
}
