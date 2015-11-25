package com.hgames.gdx.screen;

import com.badlogic.gdx.Gdx;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;

import squidpony.squidmath.Coord;

/**
 * @author Clément Hurlin
 */
public class ScreenSizeManager {

	public final int screenWidth;
	public final int screenHeight;

	public final int topMargin;
	public final int botMargin;
	public final int leftMargin;
	public final int rightMargin;

	public final int cellSize;

	/** The number of cells, horizontally */
	public final int wCells;

	/** The number of cells, vertically */
	public final int hCells;

	/**
	 * A fresh size manager, for the given screen size and the given cell size.
	 * 
	 * @param screenSize
	 * @param cellSize
	 */
	public ScreenSizeManager(Coord screenSize, int cellSize) {
		this.screenWidth = screenSize.x;
		if (this.screenWidth < 0)
			throw new IllegalStateException("Screen width should not be negative");
		this.screenHeight = screenSize.y;
		if (this.screenHeight < 0)
			throw new IllegalStateException("Screen height should not be negative");

		if (cellSize < 0)
			throw new IllegalStateException("Cell size should not be negative");
		this.cellSize = cellSize;

		{
			this.wCells = screenWidth / cellSize;
			final int xmargin = screenWidth - (wCells * cellSize);
			assert 0 <= xmargin;
			final int xmargindiv2 = xmargin / 2;
			if (Utils.isEven(xmargin)) {
				this.leftMargin = xmargindiv2;
				this.rightMargin = xmargindiv2;
			} else {
				this.leftMargin = xmargindiv2;
				this.rightMargin = xmargindiv2 + 1;
			}

			assert leftMargin + rightMargin == xmargin;
		}

		{
			this.hCells = screenHeight / cellSize;
			final int ymargin = screenHeight - (hCells * cellSize);
			assert 0 <= ymargin;
			final int ymargindiv2 = ymargin / 2;
			if (Utils.isEven(ymargin)) {
				this.topMargin = ymargindiv2;
				this.botMargin = ymargindiv2;
			} else {
				this.topMargin = ymargindiv2;
				this.botMargin = ymargindiv2 + 1;
			}

			assert topMargin + botMargin == ymargin;
		}

		assert leftMargin + (wCells * cellSize) + rightMargin == screenWidth;
		assert botMargin + (hCells * cellSize) + topMargin == screenHeight;
	}

	public void log() {
		Gdx.app.log(Tags.LAYOUT, String.format("Screen size: %dx%d", screenWidth, screenHeight));
		Gdx.app.log(Tags.LAYOUT,
				String.format("Displaying %d cells horizontally and %d cells vertically", wCells, hCells));
		Gdx.app.log(Tags.LAYOUT, String.format("Margins (in pixels): left:%d, right:%d, top:%d, bottom:%d",
				leftMargin, rightMargin, topMargin, botMargin));
	}

	public Coord toScreenSize() {
		return Coord.get(screenWidth, screenHeight);
	}

	public ScreenSizeManager changeScreenSize(int x, int y) {
		return new ScreenSizeManager(Coord.get(x, y), cellSize);
	}
}
