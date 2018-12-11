package com.hgames.gdx.closed.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics.DisplayMode;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.hgames.core.Global;
import com.hgames.core.Screen;
import com.hgames.core.Utils;
import com.hgames.core.achievements.Achievement.AchievementDifficulty;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.input.IKeysInterpretation;
import com.hgames.core.level.colors.ColorTheme;
import com.hgames.core.level.colors.IPixelsTheme;
import com.hgames.core.level.colors.PixelsTheme;
import com.hgames.core.messages.IMessages;
import com.hgames.core.messages.Language;
import com.hgames.core.persistent.HProperties;
import com.hgames.core.persistent.HPropertiesKeys;
import com.hgames.core.persistent.IPlatformHandler;
import com.hgames.core.sound.SoundKind;
import com.hgames.core.sound.Sounds;
import com.hgames.core.title.HTitle;
import com.hgames.gdx.closed.HPanelBuilder;
import com.hgames.gdx.closed.HPoolImpl;
import com.hgames.gdx.closed.IPlatformDependent;
import com.hgames.gdx.closed.PlatformDependent;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.HAssetManager.NinePatchFlavor;
import com.hgames.gdx.closed.backend.pixels.PixelsBackend;
import com.hgames.gdx.closed.input.GdxKeysInterpretation;
import com.hgames.gdx.closed.widget.ZoomSpinner;
import com.hgames.gdx.sound.RecordStore;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.AbstractSquidScreen;
import squidpony.squidgrid.gui.gdx.GDXMarkup;
import squidpony.squidgrid.gui.gdx.IPanelBuilder;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 * 
 * @param <T>
 *            The type of colors
 */
public abstract class AbstractScreen<I extends ILevelIdentifier, T extends Color> extends AbstractSquidScreen<T> implements Screen<I, T> {

	protected final Global global;
	protected final IKeysInterpretation keys;
	protected final IMarkup<T> markup;

	protected IMessages msgs;
	private final HAssetManager assetManager;
	private final HColorCenter<T> hcc;
	protected final RecordStore records;

	private final IPlatformDependent<I> ipd;
	private /*@Nullable*/ PixelsBackend<T> pixelsBackend;

	public Camera camera;

	public float soundVolume;

	public AbstractScreen(ScreenInput<I, T> si) {
		super(si.toSquidScreenInput());
		this.ipd = si.ipd;
		this.keys = si.keys;
		this.records = si.records;
		@SuppressWarnings("unchecked")
		final IMarkup<T> markup_ = (IMarkup<T>) new GDXMarkup();
		this.markup = markup_;
		this.assetManager = si.assetManager;
		this.hcc = si.colorCenter;
		final HProperties props = ipd.getProperties();
		this.msgs = buildMessages(PlatformDependent.getPreferredLanguage(props));
		this.global = new Global(new HPoolImpl(), ipd.newRNG(ipd.getCommandLineSeed()));
		this.soundVolume = PlatformDependent.getPreferredSoundVolume(props);
	}

	public AbstractScreen(ScreenInput<I, T> si, IMessages msgs, Global global) {
		super(si.toSquidScreenInput());
		this.ipd = si.ipd;
		this.keys = si.keys;
		this.records = si.records;
		@SuppressWarnings("unchecked")
		final IMarkup<T> markup_ = (IMarkup<T>) new GDXMarkup();
		this.markup = markup_;
		this.assetManager = si.assetManager;
		this.hcc = si.colorCenter;
		this.msgs = msgs;
		this.global = global;
		this.soundVolume = PlatformDependent.getPreferredSoundVolume(ipd.getProperties());
	}

	public final IMessages buildMessages(Language language) {
		/* Warning: this method is called from the constructor */
		IMessages messages = null;
		final IMessages msgs = assetManager.getBriefMessages(language);
		switch (language) {
		case ENGLISH:
			messages = msgs;
			break;
		}
		if (messages == null) {
			Global.errLog(Tags.MESSAGES, "Unhandled language: " + language + ". Defaulting to English.");
			return buildMessages(Language.ENGLISH);
		} else
			return messages;
	}

	@Override
	public Stage buildStage() {
		final ScreenSizeManager ssm = getScreenSizeManager();
		final boolean virtual = ssm.screenWidth != Gdx.graphics.getWidth() ||
							    ssm.screenHeight != Gdx.graphics.getHeight();
		/*
		 * FitViewport required (instead of ScreenViewport) when we emulate a virtual
		 * screen (see GdxApplicationAdapter).
		 */
		final Viewport viewport = virtual ?
				new FitViewport(ssm.screenWidth, ssm.screenHeight) :
				new ScreenViewport();
		return new Stage(viewport);
	}

	public final HAssetManager getAssetManager() {
		return assetManager;
	}

	@Override
	public final HColorCenter<T> getColorCenter() {
		return hcc;
	}

	public final IPlatformDependent<I> getIPlatformDependent() {
		return ipd;
	}

	@Override
	public final IKeysInterpretation getKeys() {
		return keys;
	}

	@Override
	public IMarkup<T> getMarkup() {
		return markup;
	}

	@Override
	public final IMessages getMessages() {
		return msgs;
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

	/**
	 * @param colorTheme
	 * @param cwidth
	 * 			The cell width to use or anything negative for a default
	 * @param cheight
	 * 			The cell height to use or anything negative for a default
	 */
	public final PixelsBackend<T> getPixelsBackend(final ColorTheme colorTheme, final int cwidth,
			final int cheight) {
		if (getIPlatformDependent().isBackendAsciiOrPixels()) {
			assert false;
			return null;
		} else {
			final int width = cwidth < 0 ? getCellSize() : cwidth;
			final int height = cheight < 0 ? getCellSize() : cheight;
			boolean build = pixelsBackend == null;
			build |= pixelsBackend != null && !pixelsBackend.getPixelsTheme().getColorTheme().equals(colorTheme);
			build |= pixelsBackend != null && pixelsBackend.getCellPixelsWidth() != width;
			build |= pixelsBackend != null && pixelsBackend.getCellPixelsHeight() != height;
			if (build) {
				/* Initialize it */
				final IPixelsTheme theme = new PixelsTheme(colorTheme);
				pixelsBackend = new PixelsBackend<T>(assetManager, getTitle()) {
					@Override
					public int getCellPixelsWidth() {
						return width;
					}

					@Override
					public int getCellPixelsHeight() {
						return height;
					}

					@Override
					public IPixelsTheme getPixelsTheme() {
						return theme;
					}

					// Not supported
					@Override protected T tint(IAnimate animate) { return null; }

					// Not supported
					@Override protected boolean offset(IAnimate animate, Vector2 buf) { return false; }
					
				};
			}
			return pixelsBackend;
		}
	}

	@Override
	public final IPlatformHandler getPlatformHandler() {
		return ipd;
	}

	public final ScreenSizeManager getScreenSizeManager() {
		return sizeManager;
	}

	@Override
	public final HTitle<I> getTitle() {
		return ipd.getTitle();
	}

	/**
	 * @param plusOrMinus
	 *            Whether cell size must be increased or decreased.
	 * @return Whether the resize is accepted.
	 */
	public boolean internalResize(boolean plusOrMinus) {
		final HPanelBuilder hpb = getPanelBuilder();
		final IPlatformDependent<I> platDep = getIPlatformDependent();
		final int smallestCellSize = hpb.getSmallestCellSize();
		final int largestCellSize = hpb.getLargestCellSize();

		/*
		 * Valid call, because called after buildMenu hence preferred cell size has been
		 * saved
		 */
		final int cellSizeNow = getCellSize();
		final int newCellSize = cellSizeNow + ((plusOrMinus ? 1 : -1) * hpb.getCellJump());
		if (plusOrMinus) {
			if (newCellSize > largestCellSize)
				return false;
		} else {
			if (newCellSize < smallestCellSize)
				return false;
		}
		final BitmapFont font = hpb.getFontSafely(false, newCellSize);
		if (font == null)
			/* No change */
			return false;

		/* Store new desired cell size, which will make next screen change its size */
		Global.infoLog(Tags.LAYOUT, "Changing desired cell size: " + cellSizeNow + "->" + newCellSize);
		final HProperties props = platDep.getProperties();
		props.setProperty(HPropertiesKeys.DESIRED_CELL_SIZE, String.valueOf(newCellSize));
		platDep.writePreferences(props);

		resize(sizeManager.screenWidth, sizeManager.screenHeight);

		return true;
	}

	@Override
	public final long playSound(String identifier) {
		final Sound sound = records.get(identifier);
		if (sound == null) {
			Global.errLog(Tags.SOUND, "Unknown sound: " + identifier);
			return -2;
		} else if (soundVolume <= 0)
			/* Don't call the sound system, it logs stuff on GWT; it's annoying */
			return -1;
		else
			return sound.play(soundVolume);
	}

	@Override
	public final long playSoundKind(IRNG detail, SoundKind skind) {
		String sound = null;
		switch (skind) {
		case MONSTER_IS_HIT:
			switch (detail.nextInt(2)) {
			case 0: sound = Sounds.sfx100v2_metal_01; break;
			case 1: sound = Sounds.sfx100v2_metal_04; break;
			}
			break;
		case PLAYER_OR_ALLY_IS_HIT:
			switch (detail.nextInt(2)) {
			case 0: sound = Sounds.sfx100v2_wood_hit_01; break;
			case 1: sound = Sounds.sfx100v2_wood_hit_02; break;
			case 2: sound = Sounds.sfx100v2_wood_hit_03; break;
			}
			break;
		default:
			assert false;
			return -2;
		}
		if (sound == null) return -2;
		return playSound(sound);
	}

	/**
	 * @param delta
	 *            the time span between the current frame and the last frame in
	 *            seconds. Might be smoothed over n frames.
	 */
	public final void render(float delta) {
		render0(delta);
	}

	public abstract void render0(float delta);

	public final void setCellSize(int cellSize) {
		this.sizeManager = new ScreenSizeManager(sizeManager.screenWidth, sizeManager.screenHeight, cellSize, cellSize);
		sizeManager.log();
	}

	public final void setMessages(Language language) {
		this.msgs = buildMessages(language);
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
		return new ScreenInput<I, T>(ipb, ipd, keys, assetManager, sizeManager.toScreenSize(), hcc, ipb, records);
	}

	/** Adjust the volume. @return Whether something changed. */
	public boolean volume(boolean downOrUp) {
		if (downOrUp) {
			if (soundVolume <= 0.0f)
				/* At minimum already */
				return false;
		} else {
			if (1.0f <= soundVolume)
				/* At maximum already */
				return false;
		}

		final float novelf = soundVolume + (downOrUp ? -0.1f : 0.1f);
		assert 0.0f < novelf && novelf <= 1.0f;
		final int novel = (int) Math.floor(novelf);
		assert (novel / 10f) == novelf; // no precision should be lost
		assert 0 <= novel && novel <= 10;

		/* Change in runtime */
		soundVolume = novelf;

		/* Change on disk */
		final HProperties props = ipd.getProperties();
		final String stored = String.valueOf(novel);
		props.setProperty(HPropertiesKeys.SOUND_VOLUME, stored);
		Global.infoLog(Tags.STORAGE, "Storing sound volume: " + stored);
		ipd.writePreferences(props);

		return true;
	}

	/**
	 * @param csize
	 *            The cell size to use or anything negative to find it automatically
	 */
	protected Actor buildZSpinner(boolean plugInputProcessor, int csize) {
		/*
		 * Valid call, because called after buildMenu hence preferred cell size has been
		 * saved
		 */
		final int cellSize = 0 <= csize ? csize : getCellSize();
		final ZoomSpinner zspinner = new ZoomSpinner(this, cellSize);
		final float pad = 4;
		final float x = sizeManager.screenWidth - (cellSize * 2) - pad;
		final float y = sizeManager.cellHeight;
		final Table borderer = new Table();
		borderer.add(zspinner);
		borderer.setSize(zspinner.getWidth() + pad, zspinner.getHeight() + pad);
		borderer.setBackground(getAssetManager().getButtonNinePatch(NinePatchFlavor.TRANS_CENTER));
		final Actor result = borderer;
		result.setPosition(x, y);

		if (plugInputProcessor) {
			final IKeysInterpretation keysInterpretation = new GdxKeysInterpretation();
			result.addListener(new InputListener() {

				@Override
				public boolean keyTyped(InputEvent event, char character) {
					final Boolean offset = keysInterpretation.isOffset(character);
					return offset != null && internalResize(offset.booleanValue());
				}

				@Override
				public boolean scrolled(InputEvent event, float x_, float y_, int amount) {
					return internalResize(amount < 0);
				}
			});
		}

		return result;
	}

	/** @return The preferred cell size (in pixels) */
	protected int getCellSize() {
		return sizeManager.cellWidth;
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

	protected void switchToFullScreen() {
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

	protected void switchToWindowedMode() {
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

	/**
	 * A dumb container holding the state to build an {@link AbstractScreen}.
	 * 
	 * @author smelC
	 */
	public static class ScreenInput<I extends ILevelIdentifier, T> {

		public final HAssetManager assetManager;
		public final HColorCenter<T> colorCenter;
		public final RecordStore records;

		public final IPanelBuilder hpb;
		public final IPlatformDependent<I> ipd;
		public final Coord screenSize;

		private final IKeysInterpretation keys;
		private final int mapCellSize;

		public ScreenInput(IPanelBuilder ipb, IPlatformDependent<I> ipd, IKeysInterpretation keys,
				HAssetManager assetManager, Coord screenSize,
				HColorCenter<T> colorCenter, IPanelBuilder hpb, RecordStore records) {
			this.ipd = ipd;
			this.keys = keys;
			this.assetManager = assetManager;
			this.screenSize = screenSize;
			this.mapCellSize = getCellSize(ipb, ipd, screenSize.x, screenSize.y);
			this.colorCenter = colorCenter;
			this.records = records;
			this.hpb = hpb;
		}

		protected SquidScreenInput<T> toSquidScreenInput() {
			return new SquidScreenInput<T>(toScreenSizeManager(), colorCenter, hpb);
		}

		private ScreenSizeManager toScreenSizeManager() {
			return new ScreenSizeManager(screenSize.x, screenSize.y, mapCellSize, mapCellSize);
		}

		/**
		 * @param desiredCellSize_
		 *            The cell size to use, or {@code -1} to let this algorithm choose.
		 * @return The cell size to use, trying to honor {@code desiredCellSize}.
		 */
		private static int chooseCellSize(IPanelBuilder ipb, int desiredCellSize_, int screenWidth, int screenHeight) {
			if (desiredCellSize_ < 0) {
				/* Let's choose on our own */
				/* We would like 18 cells height, and 32 cells wide (16/9 ratio) */
				final int hsize = screenWidth / 18;
				final int vsize = screenHeight / 32;
				int mean = (hsize + vsize) / 2;
				if (!Utils.isEven(mean)) {
					if (ipb.cellSizeTooSmall(mean))
						mean += 1;
					else
						mean -= 1;
				}
				assert Utils.isEven(mean);

				/* Recurse */
				return chooseCellSize(ipb, mean, screenWidth, screenHeight);
			} else {
				final int sz = Utils.isEven(desiredCellSize_) ? desiredCellSize_ : desiredCellSize_ - 1;
				assert Utils.isEven(sz);
				return ipb.adjustCellSize(sz);
			}
		}

		/**
		 * This method must be called after having stored a preferred cell size
		 * 
		 * @return The cell size. Normally taken from the preferences, because it must
		 *         have been written already, but allows a fallback method just in case.
		 */
		private static int getCellSize(IPanelBuilder hpb, IPlatformDependent<?> plat, int screenWidth,
				int screenHeight) {
			final HProperties props = plat.getProperties();
			int cellSizeNow = PlatformDependent.getDesiredCellSize(props);
			if (cellSizeNow < 0) {
				/*
				 * Use the screen size as a hint, this is important when launching the game for
				 * the very first time.
				 */
				return chooseCellSize(hpb, -1, screenWidth, screenHeight);
			} else
				return cellSizeNow;
		}

	}
}
