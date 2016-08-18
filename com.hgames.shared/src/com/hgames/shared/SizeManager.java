package com.hgames.shared;

import java.io.Serializable;

import squidpony.squidmath.Coord;

/**
 * The class that keeps tracks of all sizes (screen, maps, panels, etc.).
 * 
 * @author smelC
 */
public class SizeManager implements Serializable {

	/** In pixels */
	public final int screenWidth;

	/** In pixels */
	public final int screenHeight;

	/** Whether the layout is for a wide screen, or a tall screen */
	public final boolean wide;

	/** The width of cells in the map and the status panel */
	public final int cellWidth;
	/** The height of cells in the map and the status panel */
	public final int cellHeight;

	/** The margin that is all along painted black, on the left */
	public final int leftMargin;
	/** The margin that is all along painted black, on the right */
	public final int rightMargin;

	/** The margin that is all along painted black, at the top */
	public final int topMargin;

	/** A map-wide margin, in between the status panel and the map panel */
	public final int statusPanelMapMarginHeight;

	/** A map-wide margin, in between the map and the info panel. */
	public final int mapInfoPanelMarginHeight;

	/** The margin that is all along painted black, at the bottom */
	public final int botMargin;

	/**
	 * The width of the map. It may not be entirely visible (see
	 * {@link #getFullScreenHorizontalCells()}).
	 */
	public static final int MAP_WIDTH = 60;

	/**
	 * The height of the map. It may not be entirely visible (see
	 * {@link #getFullScreenVerticalCells()}).
	 */
	public static final int MAP_HEIGHT = 30;

	/** The maximum size of the info panel */
	private static final int INFO_PANEL_MAX_HEIGHT = 4;

	private static final int MIN_MAP_CELL_SIZE = 12;

	private static final long serialVersionUID = -8873481519865783445L;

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

		int totalVerticalMargin = screenSize.y - (getAllElementsVerticallCells() * cellHeight);
		if (totalVerticalMargin < 0)
			throw new IllegalStateException("Computation of layout is wrong");
		{
			if (totalVerticalMargin == 0) {
				this.botMargin = 0;
				this.topMargin = 0;
				this.statusPanelMapMarginHeight = 0;
				this.mapInfoPanelMarginHeight = 0;
			} else if (totalVerticalMargin == 1) {
				totalVerticalMargin = 0;
				this.statusPanelMapMarginHeight = 1;
				this.mapInfoPanelMarginHeight = 0;
				this.botMargin = totalVerticalMargin / 2;
				this.topMargin = Utils.isEven(totalVerticalMargin) ? totalVerticalMargin / 2
						: (totalVerticalMargin / 2) + 1;
			} else {
				totalVerticalMargin -= 2;
				this.statusPanelMapMarginHeight = 1;
				this.mapInfoPanelMarginHeight = 1;
				this.botMargin = totalVerticalMargin / 2;
				this.topMargin = Utils.isEven(totalVerticalMargin) ? totalVerticalMargin / 2
						: (totalVerticalMargin / 2) + 1;
			}
		}

		final int totalHorizontalMargin = screenSize.x - (getAllElementsHorizontalCells() * cellWidth);
		if (totalHorizontalMargin < 0)
			throw new IllegalStateException("Computation of layout is wrong");
		this.leftMargin = totalHorizontalMargin / 2;
		this.rightMargin = Utils.isEven(totalHorizontalMargin) ? leftMargin : leftMargin + 1;

		assert getFullScreenHorizontalCells() * cellWidth <= screenWidth;
		assert getFullScreenVerticalCells() * cellHeight <= screenHeight;

		assert leftMargin + (getAllElementsHorizontalCells() * cellWidth) + rightMargin == screenWidth;
		assert botMargin + statusPanelMapMarginHeight + (getAllElementsVerticallCells() * cellHeight)
				+ mapInfoPanelMarginHeight + topMargin == screenHeight;

		assert getAllElementsVerticallCells() == getVisibleVerticalCellsOfMap() + getInfoPanelVerticallCells()
				+ getStatusPanelVerticalCells() : "Number of vertical cells: " + getFullScreenVerticalCells()
						+ ". It differs from " + getVisibleVerticalCellsOfMap() + "+"
						+ getInfoPanelVerticallCells() + "+" + getStatusPanelVerticalCells()
						+ " (number of vertical map cells + info panel height + status panel height)";

		assert leftMargin + ((getVisibleHorizontalCellsOfMap() + getInventoryWidth()) * cellWidth)
				+ rightMargin == screenWidth;
		assert botMargin + statusPanelMapMarginHeight
				+ ((getVisibleVerticalCellsOfMap() + getInfoPanelVerticallCells()
						+ getStatusPanelVerticalCells()) * cellHeight)
				+ mapInfoPanelMarginHeight + topMargin == screenHeight;

		// log();
	}

	/**
	 * @return The number of cells of the maps that are visible vertically, now.
	 */
	/* If this method is changed, then so should be #getInfoPanelHeight() */
	public int getVisibleVerticalCellsOfMap() {
		final int nbCells = getFullScreenVerticalCells();

		return Math.min(nbCells - (getInfoPanelVerticallCells() + getStatusPanelVerticalCells()), MAP_HEIGHT);
	}

	/**
	 * @return The number of cells of the maps that are visible horizontally,
	 *         now.
	 */
	public int getVisibleHorizontalCellsOfMap() {
		return Math.max(0, Math.min(getFullScreenHorizontalCells() - getInventoryWidth(), MAP_WIDTH));
	}

	/**
	 * @return The map's bottom left location, in pixels. Margin aware.
	 */
	public Coord getMapBottomLeft() {
		return Coord.get(leftMargin,
				botMargin + (getStatusPanelVerticalCells() * cellHeight) + statusPanelMapMarginHeight);
	}

	/**
	 * @return The number of cells (vertically) of the info panel.
	 */
	public int getInfoPanelVerticallCells() {
		final int nbCells = getFullScreenVerticalCells();
		if (nbCells <= 12)
			return wide ? 1 : 2;
		else if (nbCells <= 24)
			return wide ? 2 : 3;
		else
			return wide ? 3 : INFO_PANEL_MAX_HEIGHT;
	}

	/**
	 * @return The width (in pixels) of the info panel.
	 */
	public int getInfoPanelPixelsWidth() {
		return getAllElementsPixelsWidth();
	}

	/**
	 * @return The height (in pixels) of the info panel.
	 */
	public int getInfoPanelPixelsHeight() {
		return getInfoPanelVerticallCells() * cellHeight;
	}

	/**
	 * @return The bottom left location, in pixels, of the info panel. (0,0) is
	 *         the bottom left. Margin-aware.
	 */
	public Coord getInfoPanelBottomLeft() {
		final Coord mapLeft = getMapBottomLeft();
		return mapLeft.translate(0, (getVisibleVerticalCellsOfMap() * cellHeight) + mapInfoPanelMarginHeight);
	}

	/**
	 * @return The number of cells (vertically) of the status panel.
	 */
	public int getStatusPanelVerticalCells() {
		final int nbCells = getFullScreenVerticalCells();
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
	public int getStatusPanelHorizontalCells() {
		return getVisibleHorizontalCellsOfMap();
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
	public int getFullScreenHorizontalCells() {
		final double ratio = screenWidth / cellWidth;
		return (int) Math.floor(ratio);
	}

	/**
	 * @return The total number of cells, vertically. It is very dumb, it is
	 *         just the screen's height divided by the cells height.
	 */
	public int getFullScreenVerticalCells() {
		final double ratio = screenHeight / cellHeight;
		return (int) Math.floor(ratio);
	}

	/**
	 * @return The number of cells that UI elements span, vertically; given
	 *         cells of size {@link #cellHeight}.
	 */
	public int getAllElementsVerticallCells() {
		return getStatusPanelVerticalCells() + getVisibleVerticalCellsOfMap() + getInfoPanelVerticallCells();
	}

	/**
	 * @return The number of cells that UI elements span.
	 */
	public int getAllElementsHorizontalCells() {
		return getVisibleHorizontalCellsOfMap() + getInventoryWidth();
	}

	/**
	 * @return The number of pixels that UI elements span, horizontally. That's
	 *         the screen's width, minus the right and left margins.
	 */
	public int getAllElementsPixelsWidth() {
		return screenWidth - (leftMargin + rightMargin);
	}

	/**
	 * @return The number of pixels that UI elements span, vertically. That's
	 *         the screen's height, minus the bottom and top margins.
	 */
	public int getAllElementsPixelsHeight() {
		return screenHeight - (leftMargin + rightMargin);
	}

	public int getStatusPanelMapMarginHeight() {
		return statusPanelMapMarginHeight;
	}

	/**
	 * @return The width of the inventory, in number of map cells.
	 */
	public int getInventoryWidth() {
		final int nb = getFullScreenHorizontalCells();
		if (nb <= 4)
			return 1;
		else if (nb <= 8)
			return 2;
		else if (nb <= 12)
			return 3;
		else if (nb <= 16)
			return 4;
		else
			return 5;
	}

	/**
	 * @return The height of the inventory, in number of map cells.
	 */
	public int getInventoryHeight() {
		return getVisibleVerticalCellsOfMap();
	}

	/**
	 * @return The width of the inventory, in pixels. Recall that the inventory
	 *         has no margin.
	 */
	public int getInventoryPixelsWidth() {
		return getInventoryWidth() * cellWidth;
	}

	/**
	 * @return The height of the inventory, in pixels. Recall that the inventory
	 *         has no margin.
	 */
	public int getInventoryPixelsHeight() {
		return getInventoryHeight() * cellHeight;
	}

	public int getInventoryBottomLeft(boolean xOrY) {
		if (xOrY) {
			return leftMargin + (getVisibleHorizontalCellsOfMap() * cellWidth);
		} else {
			return botMargin + (getStatusPanelVerticalCells() * cellHeight);
		}
	}

	public Coord getInventoryBottomLeft() {
		return Coord.get(getInventoryBottomLeft(true), getInventoryBottomLeft(false));
	}

	public Coord getPixelsCenter() {
		return Coord.get(screenWidth / 2, screenHeight / 2);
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
		System.out.println("Screen size: " + screenWidth + 'x' + screenHeight);
		System.out.println("Displaying " + getFullScreenHorizontalCells() + " map cells horizontally and "
				+ getFullScreenVerticalCells() + " map cells vertically");
		System.out.println("Margins (in pixels): left:" + leftMargin + ", right:" + rightMargin + ", top:"
				+ topMargin + ", bottom:" + botMargin);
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

	private static int determineCellWidth(Coord screenSize, int desiredCellSize) {
		int cellSize = desiredCellSize;

		if (fits(screenSize, cellSize))
			return cellSize;
		else {
			/* Try to decrease cell size */
			int current = Utils.isEven(desiredCellSize) ? desiredCellSize : desiredCellSize++;
			while (MIN_MAP_CELL_SIZE <= current) {
				current -= 2;
				if (fits(screenSize, current))
					break;
			}
			if (!fits(screenSize, current))
				throw new IllegalStateException("Screen is too small: " + screenSize.x + "x" + screenSize.y);
			return current;
		}
	}

	/**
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
	/* We need at least 8 cells height */
	private static boolean fits(Coord screenSize, int mapCellSize) {
		return mapCellSize * 8 <= screenSize.y;
	}
}
