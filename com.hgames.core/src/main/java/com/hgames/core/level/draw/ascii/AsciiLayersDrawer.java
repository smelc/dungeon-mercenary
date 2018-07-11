package com.hgames.core.level.draw.ascii;

import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.level.Level;
import com.hgames.core.level.draw.AbstractLayersDrawer;
import com.hgames.lib.collection.array.ArrayBuilder;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 *
 * @param <T>
 */
public final class AsciiLayersDrawer<T> extends AbstractLayersDrawer<T> {

	private final ArrayBuilder<T> ab;

	/** The layers, that have the size of the viewport (like the SquidPanels) */
	private AsciiLayers<T> layers;

	public AsciiLayersDrawer(ArrayBuilder<T> ab) {
		this.ab = ab;
	}

	public AsciiLayers<T> getLayers() {
		return layers;
	}

	@Override
	public boolean isAsciiOrTile() {
		return true;
	}

	@Override
	public void setLevelAndViewport(Level<?, T> level, int horizontalVisibleCells, int verticalVisibleCells) {
		super.setLevelAndViewport(level, horizontalVisibleCells, verticalVisibleCells);

		if (layers == null || layers.getNumberOfHorizontalVisibleCells() != horizontalVisibleCells
				|| layers.getNumberOfVerticalVisibleCells() != verticalVisibleCells)
			layers = new AsciiLayers<T>(ab, horizontalVisibleCells, verticalVisibleCells);
	}

	@Override
	protected void setBackground(int x, int y, T t) {
		layers.bgColors[x][y] = t;
	}

	@Override
	protected void setCell(int x, int y, IMapCell mc, boolean visible, boolean b0, boolean b1, boolean b2, boolean b3) {
		Global.errLog(Tags.RENDER, "setCell should not be called in ASCII backend");
	}

	@Override
	protected void setFow(int x, int y, T t) {
		layers.fow[x][y] = t;
	}

	@Override
	protected void setLight(int x, int y, T light) {
		layers.lights[x][y] = light;
	}

	@Override
	protected void setLightUnderFow(int x, int y, T light) {
		layers.lightsUnderFow[x][y] = light;
	}

	@Override
	protected void setLightUnderFowMean(Coord abs, T toMeanWith) {
		final T t = layers.lightsUnderFow[abs.x][abs.y];
		final T mean = level.getColorCenter().mean(t, toMeanWith);
		layers.lightsUnderFow[abs.x][abs.y] = mean;
	}

	@Override
	protected void setNeitherKnownNorSeen(int x, int y, boolean awareVisible, boolean awareEnemyOrAlly) {
		final HColorCenter<T> colorCenter = level.getColorCenter();
		final T black = colorCenter.getBlack();
		final T transparent = colorCenter.getTransparent();
		layers.bgColors[x][y] = black;
		layers.symColors[x][y] = black;
		layers.symbols[x][y] = ' ';
		layers.lightsUnderFow[x][y] = awareVisible ? getAwarenessColor(awareEnemyOrAlly) : transparent;
		layers.fow[x][y] = transparent;
	}

	@Override
	protected void setSymbol(int x, int y, char sym, T t) {
		layers.symbols[x][y] = sym;
		layers.symColors[x][y] = t;
	}
}
