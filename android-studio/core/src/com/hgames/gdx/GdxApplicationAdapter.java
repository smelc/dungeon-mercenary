package com.hgames.gdx;

import java.util.Properties;
import java.util.concurrent.TimeUnit;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.color.ColorCenter;
import com.hgames.gdx.screen.AbstractScreen;
import com.hgames.gdx.screen.AbstractScreen.ScreenInput;
import com.hgames.gdx.screen.StartupScreen;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;

import squidpony.SquidTags;
import squidpony.squidgrid.gui.gdx.IPanelBuilder;
import squidpony.squidmath.Coord;

/**
 * @author Clément Hurlin
 */
public final class GdxApplicationAdapter extends ApplicationAdapter {

	protected final IPlatformDependent ipd;

	protected final HColorCenter<Color> colorCenter = new ColorCenter();
	protected final IPanelBuilder ipb;

	protected @Nullable AbstractScreen<?> screen;

	protected Coord screenSize;

	protected int desiredCellSize = -1;
	protected int chosenCellSize;

	public GdxApplicationAdapter() {
		this.ipd = new IPlatformDependent.Impl("ama");
		this.desiredCellSize = -1;

		Global.logger = new Global.ILogger() {
			@Override
			public void log(String tag, String message) {
				Gdx.app.log(tag, message);
			}

			@Override
			public String toString() {
				return "Forwarder to libgdx's logger";
			}
		};

		this.ipb = new HPanelBuilder(colorCenter, new AssetManager());
	}

	@Override
	public void create() {
		final int screenWidth = Gdx.graphics.getWidth();
		final int screenHeight = Gdx.graphics.getHeight();

		final @Nullable Properties properties = ipd.getPreferences();
		desiredCellSize = IPlatformDependent.Impl.getDesiredCellSize(properties);
		if (-1 != desiredCellSize) {
			Gdx.app.log(SquidTags.LAYOUT, "Loaded stored desired cell size: " + desiredCellSize);
		}

		chosenCellSize = chooseCellSize(desiredCellSize, screenWidth, screenHeight);
		screenSize = Coord.get(screenWidth, screenHeight);
		screen = new StartupScreen(new ScreenInput<Color>(ipd, screenSize, chosenCellSize, colorCenter, ipb));
	}

	@Override
	public void render() {
		final float delta = Gdx.graphics.getDeltaTime();
		if (screen.isDisposed() || screen.hasPendingResize()) {
			screen = screen.getNext();
			if (screen == null) {
				ipd.quit();
				/* Unreachable */
			}

			/* Render next screen */
			screen.render(delta);
		} else
			screen.render(delta);
	}

	@Override
	public void pause() {
		Global.log(Tags.LIFE_CYCLE, "Receiving a PAUSE event");
		if (screen != null)
			screen.pause();
	}

	@Override
	public void resize(int width, int height) {
		if (screen != null) {
			final long start = System.nanoTime();
			screen.resize(width, height);
			final long end = System.nanoTime();
			System.out.println("Handled resize in " + TimeUnit.NANOSECONDS.toMillis(end - start) + "ms");
		}
	}

	@Override
	public void resume() {
		if (screen != null)
			screen.resume();
	}

	/**
	 * @param desiredCellSize
	 *            The cell size to use, or {@code -1} to let this algorithm
	 *            choose.
	 * @return The cell size to use, trying to honor {@code desiredCellSize}.
	 */
	private int chooseCellSize(int desiredCellSize, int screenWidth, int screenHeight) {
		if (desiredCellSize < 0) {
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
			final int sz = Utils.isEven(desiredCellSize) ? desiredCellSize : desiredCellSize - 1;
			assert Utils.isEven(sz);
			return ipb.adjustCellSize(sz);
		}
	}

}
