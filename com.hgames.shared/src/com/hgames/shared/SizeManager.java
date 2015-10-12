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

	public final int desiredMapCellSize;

	public final int cellWidth;
	public final int cellHeight;

	/** The margin that is all along painted black, on the left */
	public final int leftMargin;
	/** The margin that is all along painted black, on the right */
	public final int rightMargin;

	/** The margin that is all along painted black, at the top */
	public final int topMargin;
	/** The margin that is all along painted black, at the bottom */
	public final int botMargin;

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

	/** Valid map cell size, by increasing sizes */
	protected static final int[] VALID_MAP_CELL_SIZES;

	private static final int MIN_MAP_CELL_SIZE = 12;
	private static final int MAX_MAP_CELL_SIZE = 34;

	static {
		final int diff = MAX_MAP_CELL_SIZE - MIN_MAP_CELL_SIZE;
		VALID_MAP_CELL_SIZES = new int[diff / 2];
		int now = MIN_MAP_CELL_SIZE;
		for (int i = 0; i < VALID_MAP_CELL_SIZES.length; i++) {
			VALID_MAP_CELL_SIZES[i] = now;
			now += 2;
		}
	}

	public SizeManager(Coord screenSize, int desiredMapCellSize) {
		this.screenWidth = screenSize.x;
		if (this.screenWidth < 0)
			throw new IllegalStateException("Screen width should not be negative");
		this.screenHeight = screenSize.y;
		if (this.screenHeight < 0)
			throw new IllegalStateException("Screen height should not be negative");

		if (desiredMapCellSize < 0)
			throw new IllegalStateException("Desired cell size should not be negative");
		this.desiredMapCellSize = desiredMapCellSize;

		this.cellWidth = determineCellWidth(screenSize, desiredMapCellSize);
		/* Cells are always squares for now */
		this.cellHeight = this.cellWidth;

		final int totalVerticalMargin = screenSize.y
				- ((getVisibleHeightOfMap() + getInfoPanelHeight()) * cellHeight);
		if (totalVerticalMargin < 0)
			throw new IllegalStateException("Computation of layout is wrong");
		this.botMargin = totalVerticalMargin / 2;
		this.topMargin = Utils.isEven(totalVerticalMargin) ? botMargin : botMargin + 1;

		final int totalHorizontalMargin = screenSize.x - (getVisibleWidthOfMap() * cellWidth);
		if (totalHorizontalMargin < 0)
			throw new IllegalStateException("Computation of layout is wrong");
		this.leftMargin = totalHorizontalMargin / 2;
		this.rightMargin = Utils.isEven(totalHorizontalMargin) ? leftMargin : leftMargin + 1;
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

	/**
	 * @return The total height of all elements, in pixels. Smaller or equal to
	 *         {@link #screenHeight}.
	 */
	public int getTotalHeight() {
		return (getInfoPanelHeight() + getNumberOfVerticalVisibleCells()) * cellHeight;
	}

	/**
	 * @return The total width of all elements, in pixels. Smaller or equal to
	 *         {@link #screenWidth}.
	 */
	public int getTotalWidth() {
		return getNumberOfHorizontalVisibleCells() * cellWidth;
	}

	/*
	 * The most minimal wide layout is the following (high screen):
	 * 
	 * A column on the left for the health bar and 6 horizontal map cells.
	 * 
	 * The most minimal high layout is the following (wide screen):
	 * 
	 * A line on the top for the info panel, 6 map cells, and a line at the
	 * bottom for the health bar.
	 */

	private static int determineCellWidth(Coord screenSize, int desiredMapCellSize) {
		int cellSize = desiredMapCellSize;
		if (fits(screenSize, cellSize))
			return cellSize;
		else {
			/* Try to decrease cell size */
			int current = Utils.isEven(desiredMapCellSize) ? desiredMapCellSize : desiredMapCellSize++;
			while (MIN_MAP_CELL_SIZE <= current) {
				current -= 2;
				if (fits(screenSize, current))
					break;
			}
			if (!fits(screenSize, current))
				throw new IllegalStateException(String.format("Screen is too small: %d x %d", screenSize.x,
						screenSize.y));
			return current;
		}
	}

	/**
	 * @param screenSize
	 * @param mapCellSize
	 * @return Whether {@code mapCellSize} fits the smallest layout for
	 *         {@code screenSize}.
	 */
	/* We need at least 7 cells wide and 8 cells height */
	private static boolean fits(Coord screenSize, int mapCellSize) {
		final int minPixels;
		if (screenSize.x < screenSize.y) {
			/* 'High' setup */
			minPixels = mapCellSize * 7;
			return minPixels <= screenSize.x;
		} else {
			/* 'Wide setup */
			minPixels = mapCellSize * 7;
			return minPixels <= screenSize.y * 8;
		}
	}
}
