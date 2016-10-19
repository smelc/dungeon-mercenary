package com.hgames.shared;

import squidpony.SquidTags;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class SizeManager {

	/** TODO Rename me to screenPixelWidth */
	public final int screenWidth;
	/** TODO Rename me to screenPixelWidth */
	public final int screenHeight;

	/** TODO Rename me to cellPixelWidth */
	public final int cellWidth;
	/** TODO Rename me to cellPixelHeight */
	public final int cellHeight;

	/** The total number of cells horizontally */
	public final int horizontalCells;
	/** The total number of cells vertically */
	public final int verticalCells;

	public final int pixelsWidth;
	public final int pixelsHeight;

	public final int leftMargin;
	public final int rightMargin;

	public final int botMargin;
	public final int topMargin;

	/** A map-wide margin, in between the status panel and the map panel */
	public final int statusPanelMapMarginHeight;

	/** A map-wide margin, in between the map and the info panel. */
	public final int mapInfoPanelMarginHeight;

	public boolean wide;

	public final int infoPanelHorizontalCells;
	public final int infoPanelVerticalCells;

	public final int infoPanelPixelsWidth;
	public final int infoPanelPixelsHeight;

	public final int infoPanelBotLeftX;
	public final int infoPanelBotLeftY;

	public final int statusPanelHorizontalCells;
	public final int statusPanelVerticalCells;

	public final int statusPanelPixelsWidth;
	public final int statusPanelPixelsHeight;

	public final int inventoryHorizontalCells;
	public final int inventoryVerticalCells;

	public final int inventoryPixelsWidth;
	public final int inventoryPixelsHeight;

	public final int inventoryPanelBotLeftX;
	public final int inventoryPanelBotLeftY;

	/** The maximum number of map cells (horizontally) that can be displayed */
	public final int mapMaximumVisibleHorizontalCells;
	/** The maximum number of map cells (vertically) that can be displayed */
	public final int mapMaximumVisibleVerticalCells;

	public final int mapMaximumVisibleHorizontalPixels;
	public final int mapMaximumVisibleVerticalPixels;

	public SizeManager(int screenPixelsWidth, int screenPixelsHeight, int cellSize) {
		this.screenWidth = screenPixelsWidth;
		this.screenHeight = screenPixelsHeight;

		this.cellWidth = cellSize;
		this.cellHeight = cellSize;

		this.horizontalCells = screenPixelsWidth / cellWidth;
		this.verticalCells = screenPixelsHeight / cellHeight;

		this.pixelsWidth = this.horizontalCells * cellWidth;
		this.pixelsHeight = this.verticalCells * cellHeight;

		int horizontalPixelDiff = screenPixelsWidth - (horizontalCells * cellWidth);
		this.leftMargin = getMargin(horizontalPixelDiff, true);
		this.rightMargin = getMargin(horizontalPixelDiff, false);

		int verticalPixelDiff = screenPixelsHeight - (verticalCells * cellHeight);
		if (0 < verticalPixelDiff) {
			this.statusPanelMapMarginHeight = 1;
			verticalPixelDiff--;
		} else
			this.statusPanelMapMarginHeight = 0;
		if (0 < verticalPixelDiff) {
			this.mapInfoPanelMarginHeight = 1;
			verticalPixelDiff--;
		} else
			this.mapInfoPanelMarginHeight = 0;

		this.botMargin = getMargin(verticalPixelDiff, true);
		this.topMargin = getMargin(verticalPixelDiff, false);

		this.wide = screenPixelsWidth >= screenPixelsHeight;

		this.infoPanelHorizontalCells = horizontalCells;
		this.infoPanelVerticalCells = verticalCells / 8;

		this.infoPanelPixelsWidth = infoPanelHorizontalCells * cellWidth;
		this.infoPanelPixelsHeight = infoPanelVerticalCells * cellHeight;

		this.infoPanelBotLeftX = leftMargin;
		this.infoPanelBotLeftY = screenHeight - (topMargin + infoPanelPixelsHeight);
		assert 0 <= infoPanelBotLeftY;

		this.statusPanelHorizontalCells = horizontalCells;
		this.statusPanelVerticalCells = this.infoPanelVerticalCells;

		this.statusPanelPixelsWidth = statusPanelHorizontalCells * cellWidth;
		this.statusPanelPixelsHeight = statusPanelVerticalCells * cellHeight;

		this.inventoryHorizontalCells = horizontalCells / 8;
		this.inventoryVerticalCells = verticalCells - (infoPanelVerticalCells + statusPanelVerticalCells);

		this.inventoryPixelsWidth = inventoryHorizontalCells * cellWidth;
		this.inventoryPixelsHeight = inventoryVerticalCells * cellHeight;

		this.inventoryPanelBotLeftX = screenPixelsWidth - (inventoryPixelsWidth + rightMargin);
		this.inventoryPanelBotLeftY = botMargin + (statusPanelVerticalCells * cellHeight)
				+ statusPanelMapMarginHeight;

		this.mapMaximumVisibleHorizontalCells = Math.max(0, horizontalCells - inventoryHorizontalCells);
		this.mapMaximumVisibleVerticalCells = inventoryVerticalCells;

		this.mapMaximumVisibleHorizontalPixels = mapMaximumVisibleHorizontalCells * cellWidth;
		this.mapMaximumVisibleVerticalPixels = mapMaximumVisibleVerticalCells * cellHeight;

		if (Global.DEBUG)
			print();

		assert leftMargin + mapMaximumVisibleHorizontalPixels + inventoryPixelsWidth
				+ rightMargin == screenWidth;
		assert leftMargin + infoPanelPixelsWidth + rightMargin == screenWidth;
		assert leftMargin + statusPanelPixelsWidth + rightMargin == screenWidth;

		assert botMargin + statusPanelPixelsHeight + statusPanelMapMarginHeight
				+ mapMaximumVisibleVerticalPixels + mapInfoPanelMarginHeight + infoPanelPixelsHeight
				+ topMargin == screenHeight;
	}

	public Coord getMapPixelsBottomLeft(int mapWidthInCells, int mapHeightInCells) {
		final int x;
		{
			final int visibleHorizontalCellsOfMap = getVisibleHorizontalCellsOfMap(mapWidthInCells);
			if (visibleHorizontalCellsOfMap <= mapWidthInCells) {
				/* Cannot display the full map or can exactly */
				x = leftMargin;
			} else {
				final int horizontalCellDiff = visibleHorizontalCellsOfMap - mapWidthInCells;
				assert 0 < horizontalCellDiff;
				final int horizontalPixelDiff = horizontalCellDiff * cellWidth;
				x = getMargin(horizontalPixelDiff, true);
			}
		}

		final int y;
		{
			final int visibleVerticalCellsOfMap = getVisibleVerticalCellsOfMap(mapHeightInCells);
			if (visibleVerticalCellsOfMap <= mapHeightInCells) {
				/* Cannot display the full map or can exactly */
				y = botMargin + (statusPanelVerticalCells * cellHeight) + statusPanelMapMarginHeight;
			} else {
				final int verticalCellDiff = visibleVerticalCellsOfMap - mapHeightInCells;
				assert 0 < verticalCellDiff;
				final int verticalPixelDiff = verticalCellDiff * cellHeight;
				y = getMargin(verticalPixelDiff, true);
			}
		}

		return Coord.get(x, y);
	}

	public int getVisibleHorizontalCellsOfMap(int mapWidthInCells) {
		return Math.min(mapMaximumVisibleHorizontalCells, mapWidthInCells);
	}

	public int getVisibleVerticalCellsOfMap(int mapHeightInCells) {
		return Math.min(mapMaximumVisibleVerticalCells, mapHeightInCells);
	}

	public Coord getInfoPanelBottomLeft() {
		return Coord.get(infoPanelBotLeftX, infoPanelBotLeftY);
	}

	public Coord getStatusPanelBottomLeft() {
		return Coord.get(leftMargin, botMargin);
	}

	/** FIXME CH INLINE */
	public int getInventoryPixelsWidth() {
		return inventoryPixelsWidth;
	}

	/** FIXME CH INLINE */
	public int getInventoryPixelsHeight() {
		return inventoryPixelsHeight;
	}

	/** FIXME CH INLINE */
	public int getAllElementsHorizontalCells() {
		return horizontalCells;
	}

	/** FIXME CH INLINE */
	public int getAllElementsVerticallCells() {
		return verticalCells;
	}

	public Coord getPixelsCenter() {
		return Coord.get(screenWidth / 2, screenHeight / 2);
	}

	/**
	 * @param plus
	 *            Whether the user pressed {@code +}.
	 */
	public boolean acceptsCellSizeOffset(IGame<?> game, boolean plus) {
		final SizeManager novel = clone(plus);
		return game.hasFontForCellOfSize(novel.cellHeight);
	}

	/** FIXME CH MOVE ME */
	public boolean acceptsCellSize(IGame<?> game, int cellSize) {
		if (!Utils.isEven(cellSize))
			return false;
		return game.hasFontForCellOfSize(cellSize);
	}

	public SizeManager changeScreenSize(int width, int height) {
		return new SizeManager(width, height, cellWidth);
	}

	public SizeManager changeCellSize(int cellSize) {
		return new SizeManager(screenWidth, screenHeight, cellSize);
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
		return new SizeManager(screenWidth, screenHeight, cellWidth + (plus ? off : -off));
	}

	private void print() {
		print("Screen width: " + screenWidth + ", screen height: " + screenHeight + ", cellWidth: "
				+ cellWidth + ", cellHeight: " + cellHeight);
		print("Horizontal cells: " + horizontalCells + ", vertical cells: " + verticalCells);
		print("pixelsWidth: " + pixelsWidth + ", pixelsHeight: " + pixelsHeight);
		print("leftMargin: " + leftMargin + ", rightMargin: " + rightMargin);
		print("botMargin: " + botMargin + ", topMargin: " + topMargin);
	}

	private void print(String s) {
		Global.infoLog(SquidTags.LAYOUT, s);
	}

	private static int getMargin(int pixels, boolean bigOrSmall) {
		if (pixels % 2 == 0)
			return pixels / 2;
		else {
			final int div = pixels / 2;
			return bigOrSmall ? (div + 1) : div;
		}
	}
}
