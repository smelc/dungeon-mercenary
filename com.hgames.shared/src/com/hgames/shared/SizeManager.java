package com.hgames.shared;

import squidpony.squidmath.Coord;

/**
 * The class that keeps tracks of all sizes (screen, maps, panels, etc.).
 * 
 * @author Clément Hurlin
 */
public class SizeManager {

	/** In pixels */
	public final int screenWidth;

	/** In pixels */
	public final int screenHeight;

	public final int cellWidth;
	public final int cellHeight;

	/**
	 * The width of the map. It may not be entirely visible (see
	 * {@link #getNumberOfHorizontalVisibleCells()}).
	 */
	public static final int MAP_WIDTH = 60;

	/**
	 * The height of the map. It may not be entirely visible (see
	 * {@link #getNumberOfVerticalVisibleCells()}).
	 */
	public static final int MAP_HEIGHT = 30;

	public SizeManager(Coord screenSize, Coord cellWidthAndHeight) {
		this.screenWidth = screenSize.x;
		if (this.screenWidth < 0)
			throw new IllegalStateException("Screen width should not be negative");
		this.screenHeight = screenSize.y;
		if (this.screenHeight < 0)
			throw new IllegalStateException("Screen height should not be negative");

		this.cellWidth = cellWidthAndHeight.x;
		if (this.cellWidth < 0)
			throw new IllegalStateException("Cell width should not be negative");
		this.cellHeight = cellWidthAndHeight.y;
		if (this.cellHeight < 0)
			throw new IllegalStateException("Cell height should not be negative");
	}

	/**
	 * @return The number of cells of the maps that are visible vertically, now.
	 */
	/* If this method is changed, then so should be #getInfoPanelHeight() */
	public int getVisibleHeightOfMap() {
		final double d = screenHeight / cellHeight;
		final int nbCells = (int) Math.floor(d);

		if (nbCells <= 12)
			return nbCells - 1;
		else if (nbCells <= 24)
			return nbCells - 2;
		else
			return nbCells - 3;
	}

	/**
	 * @return The number of cells of the maps that are visible horizontally,
	 *         now.
	 */
	public int getVisibleWidthOfMap() {
		final double d = screenWidth / cellWidth;
		return (int) Math.floor(d);
	}

	/**
	 * @return The number of cells (vertically) of the info panel.
	 */
	public int getInfoPanelHeight() {
		final int visibleMapHeight = getVisibleHeightOfMap();
		if (visibleMapHeight <= 11)
			return 1;
		else if (visibleMapHeight <= 23)
			return 2;
		else
			return 3;
	}

	/**
	 * @return The bottom left location, in pixels, of the info panel. (0,0) is
	 *         the bottom left.
	 */
	public Coord getInfoPanelBottomLeftCorner() {
		return Coord.get(0, getVisibleWidthOfMap() * cellHeight);
	}

	public int getNumberOfHorizontalVisibleCells() {
		final double ratio = screenWidth / cellWidth;
		return (int) Math.floor(ratio);
	}

	public int getNumberOfVerticalVisibleCells() {
		final double ratio = screenHeight / cellHeight;
		return (int) Math.floor(ratio);
	}

}
