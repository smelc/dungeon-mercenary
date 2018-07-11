package com.hgames.gdx.closed.backend.pixels;

import com.badlogic.gdx.graphics.Texture;
import com.hgames.core.Global;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.backend.tiles.TileCell;
import com.hgames.core.backend.tiles.TileMachine;
import com.hgames.core.backend.tiles.TileStack;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.level.Level;
import com.hgames.core.level.draw.AbstractLayersDrawer;
import com.hgames.gdx.GDXUtils;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 *
 * @param <T>
 *            The type of colors
 * 
 * @see PixelsMapBackend
 */
public final class PixelsLayersDrawer<T> extends AbstractLayersDrawer<T> {

	private TileStack[][] layers;

	private final Texture texture;
	private final TileMachine tileMachine;

	/**
	 * @param game
	 */
	public PixelsLayersDrawer() {
		this.texture = GDXUtils.createTexture(null);
		this.tileMachine = new TileMachine();
	}

	public void dispose() {
		texture.dispose();
	}

	public TileStack[][] getLayers() {
		return layers;
	}

	public int height() {
		return layers == null ? -1 : size(layers, false);
	}

	@Override
	public boolean isAsciiOrTile() {
		return false;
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
	protected void notifyOfMapViewPortChange(Game<?, T> game, int deltax, int deltay) {
		super.notifyOfMapViewPortChange(game, deltax, deltay);

		/* Layers can be null before the first drawing */
		if (layers != null) {
			// Unoptimized version
			for (int i = 0; i < layers.length; i++) {
				final TileStack[] stacks = layers[i];
				if (stacks != null) {
					for (int j = 0; j < stacks.length; j++) {
						final TileStack stack = stacks[j];
						if (stack != null)
							stack.clear();
					}
				}
			}
		}
	}

	@Override
	protected void setBackground(int x, int y, T t) {
		final boolean nop = ensureLayers();
		assert nop;
	}

	@Override
	protected void setCell(int x, int y, IMapCell mc, boolean visible, boolean telepathyVisible, boolean awareVisible,
			boolean corpseVisible, boolean highlightIsOnButNotOnThisCell) {
		ensureLayers();
		TileStack stack = layers[x][y];
		if (stack == null) {
			stack = new TileStack.Impl();
			layers[x][y] = stack;
		} else
			stack.clear();
		tileMachine.setCurrentStack(stack);
		final boolean fogOfWar = !(visible || telepathyVisible || awareVisible || corpseVisible);
		cellDrawingConfiguration.setFogOfWar(fogOfWar);
		mc.pushTiles(tileMachine, cellDrawingConfiguration);
		assert !stack.contains(Tile.FOW);
		if (fogOfWar || highlightIsOnButNotOnThisCell)
			stack.push(Tile.FOW);
		assert isValidStack(stack);
	}

	@Override
	protected void setFow(int x, int y, T t) {
		Global.errLog(Tags.RENDER, "setFow should not be called in pixels backend");
	}

	@Override
	protected void setLight(int x, int y, T light) {
	}

	@Override
	protected void setLightUnderFow(int x, int y, T light) {
		Global.errLog(Tags.RENDER, "setLightUnderFow should not be called in pixels backend");
	}

	@Override
	protected void setLightUnderFowMean(Coord abs, T t) {
		Global.errLog(Tags.RENDER, "setLightUnderFowMean should not be called in pixels backend");
	}

	@Override
	protected void setNeitherKnownNorSeen(int x, int y, boolean awareVisible, boolean awareEnemyOrAlly) {
	}

	@Override
	protected void setSymbol(int x, int y, char sym, T t) {
		Global.errLog(Tags.RENDER, "setSymbol should not be called in pixels backend");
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

	private static boolean isValidStack(TileStack stack) {
		final int size = stack.size();
		boolean fow = false;
		boolean result = true;
		for (int i = 0; i < size; i++) {
			if (fow) {
				Global.errLog(Tags.RENDER, "There's should be nothing atop fog of war");
				result &= false;
			} else
				fow |= stack.get(i) == Tile.FOW;
		}
		return result;
	}

	private static <T> int size(T[][] array, boolean widthOrHeight) {
		final int width = array.length;
		if (widthOrHeight)
			return width;
		return width == 0 ? 0 : array[0].length;
	}
}
