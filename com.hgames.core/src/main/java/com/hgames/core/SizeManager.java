package com.hgames.core;

import com.hgames.core.game.IGame;
import com.hgames.rhogue.Tags;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class SizeManager {

	public final int botMargin;
	public final int cellPixelsHeight;

	public final int cellPixelsWidth;
	/** The total number of cells horizontally */
	public final int horizontalCells;

	public final int infoPanelBotLeftX;

	public final int infoPanelBotLeftY;
	public final int infoPanelHorizontalCells;

	public final int infoPanelPixelsHeight;
	public final int infoPanelPixelsWidth;

	public final int infoPanelVerticalCells;
	/** 0 for the inventory bar */
	public final int inventoryHorizontalCells;

	/** 0 for the inventory bar */
	public final int inventoryPanelBotLeftX;

	/** 0 for the inventory bar */
	public final int inventoryPanelBotLeftY;

	/** 0 for the inventory bar */
	public final int inventoryPixelsHeight;
	/** 0 for the inventory bar */
	public final int inventoryPixelsWidth;
	/** 0 for the inventory bar */
	public final int inventoryVerticalCells;
	public final int leftMargin;
	/** A map-wide margin, in between the map and the info panel. */
	public final int mapInfoPanelMarginHeight;

	/** The maximum number of map cells (horizontally) that can be displayed */
	public final int mapMaximumVisibleHorizontalCells;
	public final int mapMaximumVisibleHorizontalPixels;

	/** The maximum number of map cells (vertically) that can be displayed */
	public final int mapMaximumVisibleVerticalCells;
	public final int mapMaximumVisibleVerticalPixels;

	/** The pixels width of the screen, margins excluded */
	public final int pixelsHeight;
	/** The pixels height of the screen, margins excluded */
	public final int pixelsWidth;

	public final int rightMargin;

	public final int rosaceNButtonsPixelsWidth;
	public final int rosaceNButtonsPixelsHeight;

	public final int screenPixelsHeight;
	public final int screenPixelsWidth;

	public final int statusPanelHorizontalCells;
	/** A map-wide margin, in between the status panel and the map panel */
	public final int statusPanelMapMarginHeight;

	public final int statusPanelPixelsHeight;
	public final int statusPanelPixelsWidth;

	public final int statusPanelVerticalCells;
	public final SizeManagerStyle sty;
	public final int topMargin;

	/** The total number of cells vertically */
	public final int verticalCells;
	public final boolean wide;

	public SizeManager(int screenPixelsWidth, int screenPixelsHeight, int cellSize, SizeManagerStyle sty) {
		this.screenPixelsWidth = screenPixelsWidth;
		this.screenPixelsHeight = screenPixelsHeight;
		this.cellPixelsWidth = cellSize;
		this.cellPixelsHeight = cellSize;
		this.sty = sty;

		this.horizontalCells = screenPixelsWidth / cellPixelsWidth;
		this.verticalCells = screenPixelsHeight / cellPixelsHeight;

		this.pixelsWidth = this.horizontalCells * cellPixelsWidth;
		this.pixelsHeight = this.verticalCells * cellPixelsHeight;

		int horizontalPixelDiff = screenPixelsWidth - (horizontalCells * cellPixelsWidth);
		this.leftMargin = getMargin(horizontalPixelDiff, true);
		this.rightMargin = getMargin(horizontalPixelDiff, false);

		int verticalPixelDiff = screenPixelsHeight - (verticalCells * cellPixelsHeight);
		final boolean horizontalStatusPanel = horizontalStatusPanel();
		if (0 < verticalPixelDiff && horizontalStatusPanel) {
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

		final int infoPanelWouldBeVCells = getInfoPanelVerticallCells(verticalCells);
		final int inventoryPanelWouldBeHCells = getInventoryPanelHorizontalCells(horizontalCells);

		this.infoPanelHorizontalCells = sty.showInfoPanel ? horizontalCells : 0;
		this.infoPanelVerticalCells = sty.showInfoPanel ? infoPanelWouldBeVCells : 0;

		this.infoPanelPixelsWidth = infoPanelHorizontalCells * cellPixelsWidth;
		this.infoPanelPixelsHeight = infoPanelVerticalCells * cellPixelsHeight;

		this.infoPanelBotLeftX = leftMargin;
		this.infoPanelBotLeftY = screenPixelsHeight - (topMargin + infoPanelPixelsHeight);
		assert 0 <= infoPanelBotLeftY;

		this.statusPanelHorizontalCells = horizontalStatusPanel ? horizontalCells : inventoryPanelWouldBeHCells;
		this.statusPanelVerticalCells = horizontalStatusPanel ? infoPanelWouldBeVCells
				: (verticalCells - (sty.showInfoPanel ? infoPanelWouldBeVCells : 0));

		this.statusPanelPixelsWidth = statusPanelHorizontalCells * cellPixelsWidth;
		this.statusPanelPixelsHeight = statusPanelVerticalCells * cellPixelsHeight;

		this.rosaceNButtonsPixelsWidth  = sty.showRosaceNButtons ? inventoryPanelWouldBeHCells * cellPixelsWidth : 0;
		this.rosaceNButtonsPixelsHeight = sty.showRosaceNButtons ? verticalCells * cellPixelsHeight : 0;

		assert !(sty.showPermanentInventoryPanel
				&& sty.showInventoryBar) : "The inventory panel and the inventory bar both at the same time is unsupported";

		if (sty.showPermanentInventoryPanel) {
			assert horizontalStatusPanel : "Vertical status panel and permanent inventory panels are incompatible";
			this.inventoryHorizontalCells = inventoryPanelWouldBeHCells;
			this.inventoryVerticalCells = verticalCells - (infoPanelVerticalCells + statusPanelVerticalCells);
			assert 0 <= inventoryVerticalCells;

			this.inventoryPixelsWidth = inventoryHorizontalCells * cellPixelsWidth;
			this.inventoryPixelsHeight = inventoryVerticalCells * cellPixelsHeight;

			this.inventoryPanelBotLeftX = screenPixelsWidth - (inventoryPixelsWidth + rightMargin);
			this.inventoryPanelBotLeftY = botMargin + (statusPanelVerticalCells * cellPixelsHeight)
					+ statusPanelMapMarginHeight;
			this.mapMaximumVisibleHorizontalCells = Math.max(0, horizontalCells - inventoryHorizontalCells);
		} else {
			/* Dummy values */
			this.inventoryHorizontalCells = 0;
			this.inventoryVerticalCells = 0;
			this.inventoryPanelBotLeftX = 0;
			this.inventoryPanelBotLeftY = 0;
			this.inventoryPixelsWidth = 0;
			this.inventoryPixelsHeight = 0;

			this.mapMaximumVisibleHorizontalCells = horizontalCells
					- (horizontalStatusPanel ? 0 : statusPanelHorizontalCells)
					- (rosaceNButtonsPixelsWidth / cellPixelsWidth);
		}
		/*
		 * If map has width 0, height cannot be different from 0 (Java 2D arrays); but
		 * this breaks the final assertion.
		 */
		this.mapMaximumVisibleVerticalCells = verticalCells
				- (infoPanelVerticalCells + (horizontalStatusPanel ? statusPanelVerticalCells : 0));

		this.mapMaximumVisibleHorizontalPixels = mapMaximumVisibleHorizontalCells * cellPixelsWidth;
		this.mapMaximumVisibleVerticalPixels = mapMaximumVisibleVerticalCells * cellPixelsHeight;

		if (Global.DEBUG)
			print();

		assert !sty.showInfoPanel || leftMargin + infoPanelPixelsWidth + rightMargin == screenPixelsWidth;
		if (horizontalStatusPanel) {
			assert leftMargin + statusPanelPixelsWidth + rightMargin == screenPixelsWidth;
			final int consumedHeight = botMargin + statusPanelPixelsHeight + statusPanelMapMarginHeight
					+ mapMaximumVisibleVerticalPixels + mapInfoPanelMarginHeight + infoPanelPixelsHeight + topMargin;
			assert consumedHeight == screenPixelsHeight;
			assert leftMargin + mapMaximumVisibleHorizontalPixels + inventoryPixelsWidth
					+ rightMargin == screenPixelsWidth;
		} else {
			// XXX CH Verify stuff
		}
	}

	/**
	 * @param plus
	 *            Whether the user pressed {@code +}.
	 */
	public boolean acceptsCellSizeOffset(IGame<?, ?> game, boolean plus) {
		final SizeManager novel = clone(game, plus);
		return game.hasFontForCellOfSize(novel.cellPixelsHeight);
	}

	public SizeManager changeCellSize(int cellSize) {
		return new SizeManager(screenPixelsWidth, screenPixelsHeight, cellSize, sty);
	}

	public SizeManager changeScreenSize(int width, int height) {
		return new SizeManager(width, height, cellPixelsWidth, sty);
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
		return new SizeManager(screenPixelsWidth, screenPixelsHeight, cellPixelsWidth + (plus ? off : -off), sty);
	}

	public Coord getInfoPanelBottomLeft() {
		return Coord.get(infoPanelBotLeftX, infoPanelBotLeftY);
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
		final boolean horizontalStatusPanel = horizontalStatusPanel();
		int x = leftMargin;
		int y = botMargin + ((horizontalStatusPanel ? statusPanelVerticalCells : 0) * cellPixelsHeight)
				+ (horizontalStatusPanel ? statusPanelMapMarginHeight : 0);
		if (sty.statusPanelDirection == Direction.LEFT)
			x += statusPanelPixelsWidth;
		else
			x += rosaceNButtonsPixelsWidth;
		return Coord.get(x, y);
	}

	/** The center of the whole screen */
	public Coord getPixelsCenter() {
		return Coord.get(screenPixelsWidth / 2, screenPixelsHeight / 2);
	}

	public Coord getRosaceNButtonsBottomLeft() {
		return getStatusPanelBottomLeft(sty.statusPanelDirection.opposite());
	}

	/**
	 * @param dir
	 * 			The direction to consider, or null to consider the current direction.
	 * @return
	 */
	public Coord getStatusPanelBottomLeft(/*@Nullable*/ Direction dir) {
		final Direction considereddir = dir == null ? sty.statusPanelDirection : dir;
		if (considereddir == Direction.DOWN)
			return Coord.get(leftMargin, botMargin);
		else {
			final int y = botMargin;
			final int x;
			if (considereddir == Direction.RIGHT)
				x = screenPixelsWidth - rightMargin - statusPanelPixelsWidth;
			else {
				assert considereddir == Direction.LEFT;
				x = leftMargin;
			}
			return Coord.get(x, y);
		}
	}

	public int getVisibleHorizontalCellsOfMap(int mapWidthInCells) {
		return Math.min(mapMaximumVisibleHorizontalCells, mapWidthInCells);
	}

	public int getVisibleVerticalCellsOfMap(int mapHeightInCells) {
		return Math.min(mapMaximumVisibleVerticalCells, mapHeightInCells);
	}

	private boolean horizontalStatusPanel() {
		return sty.statusPanelDirection == Direction.DOWN;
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

	public static int getInfoPanelVerticallCells(int fullScreenCells) {
		return fullScreenCells / 8;
	}

	private static int getInventoryPanelHorizontalCells(int horizontalCells) {
		return horizontalCells / 8;
	}

	private static int getMargin(int pixels, boolean bigOrSmall) {
		if (pixels % 2 == 0)
			return pixels / 2;
		else {
			final int div = pixels / 2;
			return bigOrSmall ? (div + 1) : div;
		}
	}

	/**
	 * Flags controlling {@link SizeManager}
	 * 
	 * @author smelC
	 */
	public static class SizeManagerStyle {

		public final boolean showPermanentInventoryPanel;
		public final boolean showInventoryBar;
		public final boolean showInfoPanel;
		/** One of DOWN, LEFT, or RIGHT */
		public final Direction statusPanelDirection;
		public final boolean showRosaceNButtons;

		public SizeManagerStyle(boolean showPermanentInventoryPanel, boolean showInventoryBar, boolean showInfoPanel,
				Direction statusPanelDirection, boolean showRosaceNButtons) {
			this.showPermanentInventoryPanel = showPermanentInventoryPanel;
			this.showInventoryBar = showInventoryBar;
			this.showInfoPanel = showInfoPanel;
			this.showRosaceNButtons = showRosaceNButtons;

			switch (statusPanelDirection) {
			case DOWN:
			case LEFT:
			case RIGHT:
				break;
			case DOWN_LEFT:
			case DOWN_RIGHT:
			case NONE:
			case UP:
			case UP_LEFT:
			case UP_RIGHT:
				Global.errLog(Tags.LAYOUT, "Unexpected status panel position: " + statusPanelDirection
						+ ". Expected one of DOWN, LEFT, or RIGHT");
			}

			this.statusPanelDirection = statusPanelDirection;
		}

	}
}
