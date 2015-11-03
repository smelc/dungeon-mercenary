package com.hgames.gdx;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.color.ColorCenter;
import com.hgames.gdx.panel.SquidPanelBuilder;
import com.hgames.gdx.screen.AbstractScreen;
import com.hgames.gdx.screen.AbstractScreen.ScreenInput;
import com.hgames.gdx.screen.StartupScreen;
import com.hgames.shared.IPlatformDependent;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;

import squidpony.squidmath.Coord;

/**
 * @author Clément Hurlin
 */
public final class GdxApplicationAdapter extends ApplicationAdapter {

	protected final IPlatformDependent ipd;

	protected final HColorCenter<Color> colorCenter = new ColorCenter();

	protected @Nullable AbstractScreen<?> screen;

	protected Coord screenSize;

	protected final int desiredCellSize;
	protected int chosenCellSize;

	/**
	 * Constructor to let the game decide the cell size.
	 */
	public GdxApplicationAdapter(IPlatformDependent ipd) {
		this(ipd, -1);
	}

	/**
	 * @param desiredCellSize
	 *            The desired size of (map) cells, or {@code -1} to let the game
	 *            choose.
	 */
	public GdxApplicationAdapter(IPlatformDependent ipd, int desiredCellSize) {
		this.ipd = ipd;
		this.desiredCellSize = desiredCellSize;
	}

	@Override
	public void create() {
		final int screenWidth = Gdx.graphics.getWidth();
		final int screenHeight = Gdx.graphics.getHeight();

		chosenCellSize = chooseCellSize(desiredCellSize, screenWidth, screenHeight);
		screenSize = Coord.get(screenWidth, screenHeight);
		screen = new StartupScreen(new ScreenInput<Color>(ipd, screenSize, chosenCellSize, colorCenter));
	}

	@Override
	public void render() {
		if (screen.isDisposed()) {
			screen = screen.getNext();
			if (screen == null) {
				ipd.quit();
				/* Unreachable */
			}

			/* Render next screen */
			screen.render(0);
		} else
			screen.render(0);
	}

	@Override
	public void resize(int width, int height) {
		// game.resize(width, height);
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
				if (SquidPanelBuilder.cellSizeTooSmall(mean))
					mean += 1;
				else
					mean -= 1;
			}
			assert Utils.isEven(mean);

			return chooseCellSize(mean, screenWidth, screenHeight);
		} else {
			final int sz = Utils.isEven(desiredCellSize) ? desiredCellSize : desiredCellSize - 1;
			assert Utils.isEven(sz);
			return SquidPanelBuilder.adjustCellSize(sz);
		}
	}

}
