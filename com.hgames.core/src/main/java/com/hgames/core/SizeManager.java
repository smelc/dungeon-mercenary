package com.hgames.core;

import com.hgames.core.game.IGame;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class SizeManager {

	public final int screenPixelsWidth;
	public final int screenPixelsHeight;

	public final int cellPixelsWidth;
	public final int cellPixelsHeight;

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

	public final boolean showPermanentInventoryPanel;
	public final boolean showInventoryBar;
	public final boolean showInventoryBarDeco;
	public final boolean wide;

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

	/**
	 * Includes the decoration's size when showing the inventory bar. For the
	 * inventory bar this is the maximum number of cells, but it may be less.
	 */
	public final int inventoryHorizontalCells;
	public final int inventoryVerticalCells;

	/**
	 * Includes the decoration's size when showing the inventory bar. For the
	 * inventory bar, this is the maximum width, but it may be less.
	 */
	public final int inventoryPixelsWidth;
	public final int inventoryPixelsHeight;

	/** Consider the decoration if the inventory bar is shown */
	public final int inventoryPanelBotLeftX;
	public final int inventoryPanelBotLeftY;

	/** The maximum number of map cells (horizontally) that can be displayed */
	public final int mapMaximumVisibleHorizontalCells;
	/** The maximum number of map cells (vertically) that can be displayed */
	public final int mapMaximumVisibleVerticalCells;

	public final int mapMaximumVisibleHorizontalPixels;
	public final int mapMaximumVisibleVerticalPixels;

	public SizeManager(int screenPixelsWidth, int screenPixelsHeight, int cellSize, boolean showPermanentInventoryPanel,
			boolean showInventoryBar) {
		this.screenPixelsWidth = screenPixelsWidth;
		this.screenPixelsHeight = screenPixelsHeight;
		this.cellPixelsWidth = cellSize;
		this.cellPixelsHeight = cellSize;
		this.showPermanentInventoryPanel = showPermanentInventoryPanel;
		this.showInventoryBar = showInventoryBar;

		this.horizontalCells = screenPixelsWidth / cellPixelsWidth;
		this.verticalCells = screenPixelsHeight / cellPixelsHeight;

		this.pixelsWidth = this.horizontalCells * cellPixelsWidth;
		this.pixelsHeight = this.verticalCells * cellPixelsHeight;

		int horizontalPixelDiff = screenPixelsWidth - (horizontalCells * cellPixelsWidth);
		this.leftMargin = getMargin(horizontalPixelDiff, true);
		this.rightMargin = getMargin(horizontalPixelDiff, false);

		int verticalPixelDiff = screenPixelsHeight - (verticalCells * cellPixelsHeight);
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

		this.infoPanelPixelsWidth = infoPanelHorizontalCells * cellPixelsWidth;
		this.infoPanelPixelsHeight = infoPanelVerticalCells * cellPixelsHeight;

		this.infoPanelBotLeftX = leftMargin;
		this.infoPanelBotLeftY = screenPixelsHeight - (topMargin + infoPanelPixelsHeight);
		assert 0 <= infoPanelBotLeftY;

		this.statusPanelHorizontalCells = horizontalCells;
		this.statusPanelVerticalCells = this.infoPanelVerticalCells;

		this.statusPanelPixelsWidth = statusPanelHorizontalCells * cellPixelsWidth;
		this.statusPanelPixelsHeight = statusPanelVerticalCells * cellPixelsHeight;

		assert !(showPermanentInventoryPanel
				&& showInventoryBar) : "The inventory panel and the inventory bar both at the same time is unsupported";

		if (showPermanentInventoryPanel) {
			this.inventoryHorizontalCells = horizontalCells / 8;
			this.inventoryVerticalCells = verticalCells - (infoPanelVerticalCells + statusPanelVerticalCells);
			assert 0 <= inventoryVerticalCells;

			this.inventoryPixelsWidth = inventoryHorizontalCells * cellPixelsWidth;
			this.inventoryPixelsHeight = inventoryVerticalCells * cellPixelsHeight;

			this.inventoryPanelBotLeftX = screenPixelsWidth - (inventoryPixelsWidth + rightMargin);
			this.inventoryPanelBotLeftY = botMargin + (statusPanelVerticalCells * cellPixelsHeight)
					+ statusPanelMapMarginHeight;
			this.showInventoryBarDeco = false;
			this.mapMaximumVisibleHorizontalCells = Math.max(0, horizontalCells - inventoryHorizontalCells);
		} else {
			if (showInventoryBar) {
				this.inventoryHorizontalCells = (horizontalCells / 3) * 2;
				this.showInventoryBarDeco = 8 + (2 * 2) < inventoryHorizontalCells;
				this.inventoryVerticalCells = 1;
				this.inventoryPanelBotLeftX = (screenPixelsWidth - (inventoryHorizontalCells * cellPixelsWidth)) / 2;
				this.inventoryPanelBotLeftY = botMargin + (statusPanelVerticalCells * cellPixelsHeight)
						+ statusPanelMapMarginHeight;
			} else {
				this.inventoryHorizontalCells = 0;
				this.inventoryVerticalCells = 0;
				/* Dummy values */
				this.inventoryPanelBotLeftX = 0;
				this.inventoryPanelBotLeftY = 0;
				this.showInventoryBarDeco = false;
			}

			this.mapMaximumVisibleHorizontalCells = horizontalCells;
			this.inventoryPixelsWidth = inventoryHorizontalCells * cellPixelsWidth;
			this.inventoryPixelsHeight = inventoryVerticalCells * cellPixelsHeight;
		}
		/*
		 * If map has width 0, height cannot be different from 0 (Java 2D arrays); but
		 * this breaks the final assertion.
		 */
		this.mapMaximumVisibleVerticalCells = verticalCells - (infoPanelVerticalCells + statusPanelVerticalCells);

		this.mapMaximumVisibleHorizontalPixels = mapMaximumVisibleHorizontalCells * cellPixelsWidth;
		this.mapMaximumVisibleVerticalPixels = mapMaximumVisibleVerticalCells * cellPixelsHeight;

		if (Global.DEBUG)
			print();

		if (showPermanentInventoryPanel)
			assert leftMargin + mapMaximumVisibleHorizontalPixels + inventoryPixelsWidth
					+ rightMargin == screenPixelsWidth;
		else if (showInventoryBar)
			assert leftMargin + mapMaximumVisibleHorizontalPixels + rightMargin == screenPixelsWidth;
		assert leftMargin + infoPanelPixelsWidth + rightMargin == screenPixelsWidth;
		assert leftMargin + statusPanelPixelsWidth + rightMargin == screenPixelsWidth;

		final int consumedHeight = botMargin + statusPanelPixelsHeight + statusPanelMapMarginHeight
				+ mapMaximumVisibleVerticalPixels + mapInfoPanelMarginHeight + infoPanelPixelsHeight + topMargin;
		assert consumedHeight == screenPixelsHeight;
	}

	public Coord getMapPixelsBottomLeft(int mapWidthInCells, int mapHeightInCells) {
		final Coord base = getMapPixelsBottomLeftIfTakingWholeSpace();
		int x = base.x;
		{
			if (mapWidthInCells < mapMaximumVisibleHorizontalCells) {
				/* Full map can be displayed, so we need to center it */
				final int horizontalCellDiff = mapMaximumVisibleHorizontalCells - mapWidthInCells;
				assert 0 < horizontalCellDiff;
				final int horizontalPixelDiff = horizontalCellDiff * cellPixelsWidth;
				x += getMargin(horizontalPixelDiff, true);
			}
		}

		int y = base.y;
		{
			if (mapHeightInCells < mapMaximumVisibleVerticalCells) {
				/* Full map can be displayed, so we need to center it */
				final int verticalCellDiff = mapMaximumVisibleVerticalCells - mapHeightInCells;
				assert 0 < verticalCellDiff;
				final int verticalPixelDiff = verticalCellDiff * cellPixelsHeight;
				y += getMargin(verticalPixelDiff, true);
			}
		}

		return Coord.get(x, y);
	}

	public Coord getMapPixelsBottomLeftIfTakingWholeSpace() {
		return Coord.get(leftMargin,
				botMargin + (statusPanelVerticalCells * cellPixelsHeight) + statusPanelMapMarginHeight);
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

	/** The center of the whole screen */
	public Coord getPixelsCenter() {
		return Coord.get(screenPixelsWidth / 2, screenPixelsHeight / 2);
	}

	/**
	 * @param plus
	 *            Whether the user pressed {@code +}.
	 */
	public boolean acceptsCellSizeOffset(IGame<?, ?> game, boolean plus) {
		final SizeManager novel = clone(game, plus);
		return game.hasFontForCellOfSize(novel.cellPixelsHeight);
	}

	public SizeManager changeScreenSize(int width, int height) {
		return new SizeManager(width, height, cellPixelsWidth, showPermanentInventoryPanel, showInventoryBar);
	}

	public SizeManager changeCellSize(int cellSize) {
		return new SizeManager(screenPixelsWidth, screenPixelsHeight, cellSize, showPermanentInventoryPanel,
				showInventoryBar);
	}

	/**
	 * @param plus
	 *            Whether the user pressed {@code +} or {@code -}.
	 */
	public SizeManager clone(IGame<?, ?> game, boolean plus) {
		/*
		 * Pressing 'plus' means the user wants to see less cells, i.e. to increase the
		 * cell size
		 */
		final int off = game.isBackendAsciiOrPixels() ? (Global.ASCII_OFFSET - (Utils.isEven(cellPixelsWidth) ? 0 : 1))
				: Global.PIXELS_OFFSET;
		return new SizeManager(screenPixelsWidth, screenPixelsHeight, cellPixelsWidth + (plus ? off : -off),
				showPermanentInventoryPanel, showInventoryBar);
	}

	private void print() {
		print("Screen width: " + screenPixelsWidth + ", screen height: " + screenPixelsHeight + ", cellWidth: "
				+ cellPixelsWidth + ", cellHeight: " + cellPixelsHeight);
		print("Horizontal cells: " + horizontalCells + ", vertical cells: " + verticalCells);
		print("pixelsWidth: " + pixelsWidth + ", pixelsHeight: " + pixelsHeight);
		print("map max width: " + mapMaximumVisibleHorizontalCells + ", map max height: "
				+ mapMaximumVisibleVerticalCells);
		print("leftMargin: " + leftMargin + ", rightMargin: " + rightMargin);
		print("botMargin: " + botMargin + ", topMargin: " + topMargin);
	}

	private void print(String s) {
		Global.infoLog(Tags.LAYOUT, s);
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
