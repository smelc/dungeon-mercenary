package com.hgames.gdx.screen;

import squidpony.squidmath.Coord;

import com.hgames.shared.Global;
import com.hgames.shared.Utils;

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

		if (Global.DEBUG) {
			System.out.println(String.format("Screen size: %d x %d", screenWidth, screenHeight));

			System.out.println(String.format("Displaying %d cells horizontally", wCells));
			System.out.println(String.format("Displaying %d cells vertically", hCells));
			System.out.println("left margin: " + leftMargin);
			System.out.println("right margin: " + rightMargin);
			System.out.println("top margin: " + topMargin);
			System.out.println("bottom margin: " + botMargin);
		}

		assert leftMargin + (wCells * cellSize) + rightMargin == screenWidth;
		assert botMargin + (hCells * cellSize) + topMargin == screenHeight;
	}

	public Coord toScreenSize() {
		return Coord.get(screenWidth, screenHeight);
	}
}
