package com.hgames.gdx.closed.backend.pixels;

import com.hgames.core.Global;
import com.hgames.core.backend.tiles.TileCell;
import com.hgames.core.backend.tiles.TileStack;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.level.Level;
import com.hgames.core.level.draw.AbstractLayersDrawer;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 *
 * @param <T>
 *            The type of colors
 */
public final class TilesLayersDrawer<T> extends AbstractLayersDrawer<T> {

	private TileStack[][] layers;

	/**
	 * @param game
	 */
	public TilesLayersDrawer() {
	}

	public int height() {
		return layers == null ? -1 : size(layers, false);
	}

	@Override
	public boolean isAsciiOrTile() {
		return false;
	}

	public TileStack[][] getLayers() {
		return layers;
	}

	@Override
	public void setLevelAndViewport(Level<?, T> level, int horizontalVisibleCells, int verticalVisibleCells) {
		super.setLevelAndViewport(level, horizontalVisibleCells, verticalVisibleCells);

		ensureLayers();
	}

	public int width() {
		return layers == null ? -1 : size(layers, true);
	}

	@Override
	protected void setBackground(int x, int y, T t) {
		final boolean nop = ensureLayers();
		assert nop;
	}

	@Override
	protected void setCell(int x, int y, IMapCell mc) {
		ensureLayers();
		TileStack stack = layers[x][y];
		if (stack == null) {
			stack = new TileStack.Impl();
			layers[x][y] = stack;
		} else
			stack.clear();
		mc.getTiles(stack, cellDrawingConfiguration);
	}

	@Override
	protected void setFow(int x, int y, T t) {
		Global.errLog(Tags.RENDER, "setFow should not be called in ASCII backend");
	}

	@Override
	protected void setLight(int x, int y, T light) {
		Global.errLog(Tags.RENDER, "setLight should not be called in ASCII backend");
	}

	@Override
	protected void setLightUnderFow(int x, int y, T light) {
		Global.errLog(Tags.RENDER, "setLightUnderFow should not be called in ASCII backend");
	}

	@Override
	protected void setLightUnderFowMean(Coord abs, T t) {
		Global.errLog(Tags.RENDER, "setLightUnderFowMean should not be called in ASCII backend");
	}

	@Override
	protected void setNeitherKnownNorSeen(int x, int y, boolean awareVisible, boolean awareEnemyOrAlly) {
		Global.errLog(Tags.RENDER, "setNeitherKnownNorSeen should not be called in ASCII backend");
	}

	@Override
	protected void setSymbol(int x, int y, char sym, T t) {
		Global.errLog(Tags.RENDER, "setSymbol should not be called in ASCII backend");
	}

	/** @return Whether something was done */
	private boolean ensureLayers() {
		if (layers == null || size(layers, true) != horizontalVisibleCells
				|| size(layers, false) != verticalVisibleCells) {
			if (Global.DEBUG)
				Global.infoLog(Tags.RENDER, "Allocating " + TileCell.class.getSimpleName() + "["
						+ horizontalVisibleCells + "][" + verticalVisibleCells + "]");
			layers = new TileStack[horizontalVisibleCells][verticalVisibleCells];
			return true;
		}
		return false;
	}

	private static <T> int size(T[][] array, boolean widthOrHeight) {
		final int width = array.length;
		if (widthOrHeight)
			return width;
		return width == 0 ? 0 : array[0].length;
	}
}
