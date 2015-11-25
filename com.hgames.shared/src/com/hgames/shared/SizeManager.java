package com.hgames.shared;

import java.io.Serializable;

import squidpony.squidmath.Coord;

/**
 * The class that keeps tracks of all sizes (screen, maps, panels, etc.).
 * 
 * @author Clément Hurlin
 */
public class SizeManager implements Serializable {

	/** In pixels */
	public final int screenWidth;

	/** In pixels */
	public final int screenHeight;

	/** Whether the layout is for a wide screen, or a tall screen */
	public final boolean wide;

	public final int cellWidth;
	public final int cellHeight;

	/** The margin that is all along painted black, on the left */
	public final int leftMargin;
	/** The margin that is all along painted black, on the right */
	public final int rightMargin;

	/** The margin that is all along painted black, at the top */
	public final int topMargin;

	/**
	 * The margin that is screen-wide, in between the status panel and the map
	 * panel
	 */
	public final int statusPanelMapMarginHeight;

	/** The margin that is all along painted black, at the bottom */
	public final int botMargin;

	/**
	 * The width of the map. It may not be entirely visible (see
	 * {@link #getHorizontalVisibleCells()}).
	 */
	public static final int MAP_WIDTH = 60;

	/**
	 * The height of the map. It may not be entirely visible (see
	 * {@link #getVerticalVisibleCells()}).
	 */
	public static final int MAP_HEIGHT = 30;

	/** The maximum size of the info panel */
	private static final int INFO_PANEL_MAX_HEIGHT = 4;

	/** Valid map cell size, by increasing sizes */
	protected static final int[] VALID_MAP_CELL_SIZES;

	private static final int MIN_MAP_CELL_SIZE = 12;
	private static final int MAX_MAP_CELL_SIZE = 34;

	private static final long serialVersionUID = -8873481519865783445L;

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
		this(screenSize, desiredMapCellSize, 0);
	}

	private SizeManager(Coord screenSize, int desiredMapCellSize, int userCellSizeOffset) {
		this.screenWidth = screenSize.x;
		if (this.screenWidth < 0)
			throw new IllegalStateException("Screen width should not be negative");
		this.screenHeight = screenSize.y;
		if (this.screenHeight < 0)
			throw new IllegalStateException("Screen height should not be negative");

		if (desiredMapCellSize < 0)
			throw new IllegalStateException("Desired cell size should not be negative");

		this.wide = screenHeight <= screenWidth;

		this.cellWidth = determineCellWidth(screenSize, desiredMapCellSize);
		/* Cells are always squares for now */
		this.cellHeight = this.cellWidth;

		int totalVerticalMargin = screenSize.y - (getVerticalVisibleCells() * cellHeight);
		if (totalVerticalMargin < 0)
			throw new IllegalStateException("Computation of layout is wrong");
		{
			if (totalVerticalMargin == 0) {
				this.botMargin = 0;
				this.topMargin = 0;
				/* I'm sad for this one */
				this.statusPanelMapMarginHeight = 0;
			} else {
				totalVerticalMargin--;
				this.statusPanelMapMarginHeight = 1;
				this.botMargin = totalVerticalMargin / 2;
				this.topMargin = Utils.isEven(totalVerticalMargin) ? totalVerticalMargin / 2
						: totalVerticalMargin / 2 + 1;
			}
		}

		final int totalHorizontalMargin = screenSize.x - (getHorizontalVisibleCells() * cellWidth);
		if (totalHorizontalMargin < 0)
			throw new IllegalStateException("Computation of layout is wrong");
		this.leftMargin = totalHorizontalMargin / 2;
		this.rightMargin = Utils.isEven(totalHorizontalMargin) ? leftMargin : leftMargin + 1;

		assert getTotalWidth() <= screenWidth;
		assert getTotalHeight() <= screenHeight;

		assert leftMargin + (getHorizontalVisibleCells() * cellWidth) + rightMargin == screenWidth;
		assert botMargin + statusPanelMapMarginHeight + (getVerticalVisibleCells() * cellHeight)
				+ topMargin == screenHeight;

		assert getVerticalVisibleCells() == getVisibleVerticallCellsOfMap() + getInfoPanelCellsHeight()
				+ getStatusPanelCellsHeight() : String.format(
						"Number of vertical cells: %d. It differs from %d + %d + %d (number of vertical map cells + info panel height + status panel height)",
						getVerticalVisibleCells(), getVisibleVerticallCellsOfMap(), getInfoPanelCellsHeight(),
						getStatusPanelCellsHeight());

		assert leftMargin + (getVisibleHorizontalCellsOfMap() * cellWidth) + rightMargin == screenWidth;
		assert botMargin + statusPanelMapMarginHeight
				+ ((getVisibleVerticallCellsOfMap() + getInfoPanelCellsHeight() + getStatusPanelCellsHeight())
						* cellHeight)
				+ topMargin == screenHeight;
	}

	/**
	 * @return The number of cells of the maps that are visible vertically, now.
	 */
	/* If this method is changed, then so should be #getInfoPanelHeight() */
	public int getVisibleVerticallCellsOfMap() {
		final int nbCells = getVerticalVisibleCells();

		return Math.min(nbCells - (getInfoPanelCellsHeight() + getStatusPanelCellsHeight()), MAP_HEIGHT);
	}

	/**
	 * @return The number of cells of the maps that are visible horizontally,
	 *         now.
	 */
	public int getVisibleHorizontalCellsOfMap() {
		return Math.min(getHorizontalVisibleCells(), MAP_WIDTH);
	}

	/**
	 * @return The map's bottom left location, in pixels. Margin aware.
	 */
	public Coord getMapBottomLeft() {
		return Coord.get(leftMargin, botMargin).translate(0,
				(getStatusPanelCellsHeight() * cellHeight) + statusPanelMapMarginHeight);
	}

	/**
	 * @return The number of cells (vertically) of the info panel.
	 */
	public int getInfoPanelCellsHeight() {
		final int nbCells = getVerticalVisibleCells();
		if (nbCells <= 12)
			return wide ? 1 : 2;
		else if (nbCells <= 24)
			return wide ? 2 : 3;
		else
			return wide ? 3 : INFO_PANEL_MAX_HEIGHT;
	}

	/**
	 * @return The number of cells (horizontally) of the info panel.
	 */
	public int getInfoPanelCellsWidth() {
		return getHorizontalVisibleCells();
	}

	/**
	 * @return The bottom left location, in pixels, of the info panel. (0,0) is
	 *         the bottom left. Margin-aware.
	 */
	public Coord getInfoPanelBottomLeft() {
		final Coord mapLeft = getMapBottomLeft();
		return mapLeft.translate(0, getVisibleVerticallCellsOfMap() * cellHeight);
	}

	/**
	 * @return The number of cells (vertically) of the status panel.
	 */
	public int getStatusPanelCellsHeight() {
		final int nbCells = getVerticalVisibleCells();
		if (nbCells <= 12)
			return wide ? 1 : 2;
		else if (nbCells <= 24)
			return wide ? 2 : 3;
		else
			return wide ? 3 : 4;
	}

	/**
	 * @return The number of cells (horizontally) of the status panel.
	 */
	public int getStatusPanelCellsWidth() {
		return getHorizontalVisibleCells();
	}

	/**
	 * @return The bottom left location, in pixels, of the info panel. (0,0) is
	 *         the bottom left. Margin-aware.
	 */
	public Coord getStatusPanelBottomLeft() {
		return Coord.get(leftMargin, botMargin);
	}

	/**
	 * @return The total number of cells, horizontally. Includes the map and
	 *         every other elements.
	 */
	public int getHorizontalVisibleCells() {
		final double ratio = screenWidth / cellWidth;
		return (int) Math.floor(ratio);
	}

	/**
	 * @return The total number of cells, vertically. Includes the map and every
	 *         other elements.
	 */
	public int getVerticalVisibleCells() {
		final double ratio = screenHeight / cellHeight;
		return (int) Math.floor(ratio);
	}

	/**
	 * @return The total height of all elements, in pixels. Smaller or equal to
	 *         {@link #screenHeight}. Doesn't include margins.
	 */
	public int getTotalHeight() {
		return getVerticalVisibleCells() * cellHeight;
	}

	/**
	 * @return The total width of all elements, in pixels. Smaller or equal to
	 *         {@link #screenWidth}. Doesn't include margins.
	 */
	public int getTotalWidth() {
		return getHorizontalVisibleCells() * cellWidth;
	}

	public int getStatusPanelMapMarginHeight() {
		return statusPanelMapMarginHeight;
	}

	/**
	 * @param plus
	 *            Whether the user pressed {@code +}.
	 */
	public boolean acceptsCellSizeOffset(IGame<?> game, boolean plus) {
		try {
			final SizeManager novel = clone(plus);
			return game.hasFontForCellOfSize(novel.cellHeight);
		} catch (Throwable t) {
			return false;
		}
	}

	public boolean acceptsCellSize(IGame<?> game, int cellSize) {
		if (!Utils.isEven(cellSize))
			return false;
		try {
			final SizeManager novel = new SizeManager(Coord.get(screenWidth, screenHeight), cellSize);
			return game.hasFontForCellOfSize(novel.cellHeight);
		} catch (Throwable t) {
			return false;
		}
	}

	public SizeManager changeScreenSize(int width, int height) {
		return new SizeManager(Coord.get(width, height), cellWidth);
	}

	public SizeManager changeCellSize(int cellSize) {
		return new SizeManager(Coord.get(screenWidth, screenHeight), cellSize);
	}

	public void log() {
		System.out.println(String.format("Screen size: %dx%d", screenWidth, screenHeight));
		System.out.println(String.format("Displaying %d map cells horizontally and %d map cells vertically",
				getHorizontalVisibleCells(), getVerticalVisibleCells()));
		System.out.println(String.format("Margins (in pixels): left:%d, right:%d, top:%d, bottom:%d",
				leftMargin, rightMargin, topMargin, botMargin));
	}

	/**
	 * @param plus
	 *            Whether the user pressed {@code +} or {@code -}.
	 */
	public SizeManager clone(boolean plus) {
		/*
		 * Pressing 'plus' means the user wants to see less cells, i.e. to
		 * increase the cell size
		 */
		final int off = Utils.isEven(cellWidth) ? 2 : 1;
		return new SizeManager(Coord.get(screenWidth, screenHeight), cellWidth + (plus ? off : -off));
	}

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
				throw new IllegalStateException(
						String.format("Screen is too small: %d x %d", screenSize.x, screenSize.y));
			return current;
		}
	}

	/**
	 * The most minimal wide layout is the following (high screen):
	 * 
	 * <p>
	 * A column on the left for the health bar and 6 horizontal map cells.
	 * </p>
	 * 
	 * <hr/>
	 * 
	 * The most minimal high layout is the following (wide screen):
	 * 
	 * <p>
	 * A line on the top for the info panel, 6 map cells, and a line at the
	 * bottom for the health bar.
	 * </p>
	 * 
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
