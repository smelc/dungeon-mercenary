package com.hgames.gdx.closed;

import com.badlogic.gdx.Application.ApplicationType;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics.DisplayMode;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.I18NBundle;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.persistent.HProperties;
import com.hgames.core.persistent.HPropertiesKeys;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.color.ColorCenter;
import com.hgames.gdx.closed.screen.AbstractScreen;
import com.hgames.gdx.closed.screen.AbstractScreen.ScreenInput;
import com.hgames.gdx.closed.screen.StartupScreen;
import com.hgames.gdx.gamejolt.requests.AuthRequest;
import com.hgames.gdx.gamejolt.requests.OpenSessionRequest;
import com.hgames.gdx.gamejolt.requests.PingSessionRequest;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;

import squidpony.squidgrid.gui.gdx.IPanelBuilder;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class GdxApplicationAdapter extends ApplicationAdapter {

	public final PlatformDependent<?> ipd;
	public final HAssetManager assetManager;

	protected final HColorCenter<Color> colorCenter;
	protected final IPanelBuilder ipb;

	protected/* @Nullable */AbstractScreen<?, ?> screen;

	protected Coord screenSize;

	protected int desiredCellSize = -1;
	protected int chosenCellSize;

	protected boolean initialRender = true;

	private float deltaSinceLastGameJoltPing = 0f;

	public GdxApplicationAdapter(PlatformDependent<?> ipd, String[] commandLine) {
		I18NBundle.setSimpleFormatter(true);
		I18NBundle.setExceptionOnMissingKey(false);

		final long commandLineSeed = readSeed(commandLine);
		ipd.setCommandLineSeed(commandLineSeed);

		this.ipd = ipd;
		final boolean asciiOrPixels = !Global.PIXELS;
		this.assetManager = new HAssetManager(asciiOrPixels);
		this.colorCenter = new ColorCenter(ipd.newRNG(commandLineSeed), null);
		this.desiredCellSize = -1;

		Global.logger = ipd.getLogger();

		this.ipb = new HPanelBuilder(asciiOrPixels, assetManager);

		if (0 < commandLine.length)
			Global.log(Tags.LIFE_CYCLE, "Command line parameters: " + Utils.toString(commandLine), false);

		ipd.setGameJoltAPI(ipd.buildGdxGameJolt(commandLine));
	}

	@Override
	public void create() {
		Gdx.graphics.setContinuousRendering(false);
		Gdx.graphics.requestRendering();

		if (ipd.gamejoltAPI != null) {
			ipd.gamejoltAPI.auth(new AuthRequest());
			ipd.gamejoltAPI.openSession(new OpenSessionRequest());
		}

		ipd.init(assetManager);

		Global.infoLog(Tags.LIFE_CYCLE, "Receiving a CREATE event");
		/*
		 * #screen's creation is done in resize(), as a call to create() is always
		 * followed by a call to resize(). This avoids creating a StartupScreen that
		 * gets disposed right away.
		 */
	}

	@Override
	public void render() {
		if (screen == null) {
			Global.errLog(Tags.SCREEN, "Unexpected state in " + getClass().getSimpleName()
					+ ": no screen. Recovering by creating the startup screen.");
			/* This will allocate #screen */
			resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
			return;
		}

		final float delta = Gdx.graphics.getDeltaTime();

		deltaSinceLastGameJoltPing += delta;

		if (60 < deltaSinceLastGameJoltPing) {
			if (ipd.gamejoltAPI != null) {
				ipd.gamejoltAPI.pingSession(new PingSessionRequest(null));
				Global.log(Tags.NET, "Sent a ping request to GameJolt", false);
			}
			deltaSinceLastGameJoltPing = 0;
		}

		if (screen.isDisposed() || screen.hasPendingResize()) {
			initialRender = false;

			screen = screen.getNext();
			if (screen == null) {
				ipd.quit();
				/* Unreachable */
			}

			/* Render next screen */
			screen.render(delta);
		} else {
			// final long start = System.nanoTime();
			screen.render(delta);
			// final long end = System.nanoTime();
			// System.out.println("Rendered in " +
			// TimeUnit.NANOSECONDS.toMillis(end - start) + "ms");
		}
	}

	@Override
	public void pause() {
		Global.infoLog(Tags.LIFE_CYCLE, "Receiving a PAUSE event");
		if (screen != null)
			screen.pause();
	}

	@Override
	public void resize(int width, int height) {
		Global.infoLog(Tags.LIFE_CYCLE, "Receiving a RESIZE event");
		if (screen == null) {
			/* The initial call to resize(), right after create() */
			final/* @Nullable */HProperties properties = ipd.getProperties();
			if (properties != null && Gdx.app.getType() == ApplicationType.Desktop) {
				/* Honor preferred size and fullscreen */

				if (properties.containsKey(HPropertiesKeys.PREFER_FULLSCREEN)
						&& PlatformDependent.getPreferFullscreen(properties)) {
					/* Player wants fullscreen */
					if (!Gdx.graphics.isFullscreen()) {
						/* It's not fullscreen now, let's change that */
						final DisplayMode dm = Gdx.graphics.getDisplayMode();
						final boolean set = Gdx.graphics.setFullscreenMode(dm);
						Global.infoLog(Tags.SCREEN,
								set ? ("Changed display mode to fullscreen: " + dm.width + "x" + dm.height
										+ " to honor preferences")
										: ("Could not switch to fullscreen (" + dm.width + "x" + dm.height + ")"));
					}
				} else {
					/*
					 * User does not want full screen. Is the current size the one he prefers ?
					 */
					if (properties.containsKey(HPropertiesKeys.PREFERRED_WINDOW_WIDTH)
							&& properties.containsKey(HPropertiesKeys.PREFERRED_WINDOW_HEIGHT)) {
						try {
							final int preferredWidth = Integer
									.valueOf(properties.getProperty(HPropertiesKeys.PREFERRED_WINDOW_WIDTH)).intValue();
							final int preferredHeight = Integer
									.valueOf(properties.getProperty(HPropertiesKeys.PREFERRED_WINDOW_HEIGHT))
									.intValue();
							if (width != preferredWidth || height != preferredHeight) {
								final DisplayMode dm = Gdx.graphics.getDisplayMode();
								if (preferredWidth <= dm.width && preferredHeight <= dm.height) {
									/* Can do it */
									final boolean set = Gdx.graphics.setWindowedMode(preferredWidth, preferredHeight);
									Global.infoLog(Tags.SCREEN,
											(set ? ("Could not honor preferred window size (" + preferredWidth + "x"
													+ preferredHeight + ")")
													: ("Changed window size to honor preferences") + " " + width + "x"
															+ height));
								}
							}
						} catch (NumberFormatException __) {
							/* Remove erroneous data */
							properties.remove(HPropertiesKeys.PREFERRED_WINDOW_WIDTH);
							properties.remove(HPropertiesKeys.PREFERRED_WINDOW_HEIGHT);
							Global.infoLog(Tags.STORAGE, "Cannot parse stored width and height. Erasing them.");
							ipd.writePreferences(properties);
						}
					}
				}
			}

			desiredCellSize = PlatformDependent.getDesiredCellSize(properties);
			if (-1 != desiredCellSize)
				Gdx.app.log(Tags.LAYOUT, "Loaded stored desired cell size: " + desiredCellSize);

			/* Reload, in case it changed */
			final int w = Gdx.graphics.getWidth();
			final int h = Gdx.graphics.getHeight();
			chosenCellSize = chooseCellSize(desiredCellSize, w, h);
			screenSize = Coord.get(w, h);
			@SuppressWarnings({ "rawtypes", "unchecked" })
			final ScreenInput si = new ScreenInput(ipd, assetManager, screenSize, chosenCellSize, colorCenter, ipb);
			@SuppressWarnings({ "rawtypes", "unchecked" })
			final StartupScreen startupScreen = new StartupScreen(si);
			screen = startupScreen;
			if (screen == null)
				throw Exceptions.newUnmatchedISE(Global.TITLE.getKind());
		} else {
			/* A resize during the game's life */
			final long start = System.currentTimeMillis();
			screen.resize(width, height);
			final long end = System.currentTimeMillis();
			Global.infoLog(Tags.SCREEN, "Handled resize in " + (end - start) + "ms");
			if (!Gdx.graphics.isFullscreen()) {
				/* Save preferred windowed size */
				final HProperties prefs = ipd.getProperties();
				Global.infoLog(Tags.SCREEN, "About to store preferred windowed size: " + width + "x" + height);
				prefs.setProperty(HPropertiesKeys.PREFERRED_WINDOW_WIDTH, String.valueOf(width));
				prefs.setProperty(HPropertiesKeys.PREFERRED_WINDOW_HEIGHT, String.valueOf(height));
				prefs.setProperty(HPropertiesKeys.PREFER_FULLSCREEN, String.valueOf(false));
				ipd.writePreferences(prefs);
			}
		}
	}

	@Override
	public void resume() {
		Global.infoLog(Tags.LIFE_CYCLE, "Receiving a RESUME event");
		if (screen != null)
			screen.resume();
	}

	/**
	 * @param desiredCellSize_
	 *            The cell size to use, or {@code -1} to let this algorithm choose.
	 * @return The cell size to use, trying to honor {@code desiredCellSize}.
	 */
	private int chooseCellSize(int desiredCellSize_, int screenWidth, int screenHeight) {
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

			return chooseCellSize(mean, screenWidth, screenHeight);
		} else {
			final int sz = Utils.isEven(desiredCellSize_) ? desiredCellSize_ : desiredCellSize_ - 1;
			assert Utils.isEven(sz);
			return ipb.adjustCellSize(sz);
		}
	}

	private static long readSeed(String[] commandLine) {
		long result = -1;

		if (commandLine != null) {
			for (int i = 0; i < commandLine.length; i++) {
				final String arg = commandLine[i];
				if ("--seed".equals(arg)) {
					if (i == commandLine.length - 1)
						Global.errLog(Tags.CMDLINE, "--seed should be followed by an argument");
					else {
						i++;
						final String seed = commandLine[i];
						result = Long.parseLong(seed);
						Global.infoLog(Tags.CMDLINE, "Read command line seed: " + result);
					}
				}
			}
		}

		return result;
	}

}
