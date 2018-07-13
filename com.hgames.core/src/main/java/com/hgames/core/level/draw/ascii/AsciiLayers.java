package com.hgames.core.level.draw.ascii;

import com.hgames.core.backend.IMapBackend.MapPanelKind;
import com.hgames.core.grid.Grids;
import com.hgames.lib.Exceptions;
import com.hgames.lib.GwtIncompatible;
import com.hgames.lib.collection.array.ArrayBuilder;

/**
 * @author smelC
 */
public final class AsciiLayers<T> {

	/** Background */
	public final T[][] bgColors;
	/** Foreground */
	public final char[][] symbols;
	/** Colors of symbols */
	public final T[][] symColors;
	/** Lights under the fog of war */
	public final T[][] lightsUnderFow;
	/** Fog of war */
	public final T[][] fow;
	/** Global lights */
	public final T[][] lights;

	/**
	 * An empty instance.
	 * 
	 * @param width
	 *            The minimum of the dungeon's width and the viewport's width.
	 * @param height
	 *            The minimum of the dungeon's height and the viewport's height.
	 * @param c1
	 *            An array forgotten by the caller.
	 * @param c2
	 *            An array forgotten by the caller.
	 * @param c3
	 *            An array forgotten by the caller.
	 * @param c4
	 *            An array forgotten by the caller.
	 * @param c5
	 *            An array forgotten by the caller.
	 */
	@Deprecated
	public AsciiLayers(int width, int height, T[][] c1, T[][] c2, T[][] c3, T[][] c4, T[][] c5) {
		this.bgColors = c1;
		this.symColors = c2;
		this.symbols = new char[width][height];
		this.lightsUnderFow = c3;
		this.fow = c4;
		this.lights = c5;
	}

	/**
	 * An empty instance.
	 * 
	 * @param width
	 * @param height
	 */
	public AsciiLayers(ArrayBuilder<T> ab, int width, int height) {
		this.bgColors = ab.build(width, height, false);
		this.symColors = ab.build(width, height, false);
		this.symbols = new char[width][height];
		this.lightsUnderFow = ab.build(width, height, false);
		this.fow = ab.build(width, height, false);
		this.lights = ab.build(width, height, false);
	}

	public /* @Nullable */ T[][] getColorLayer(MapPanelKind pkind) {
		switch (pkind) {
		case BG:
			return bgColors;
		case FG:
			return null;
		case FOW:
			return fow;
		case LIGHTS:
			return lights;
		case LIGHTS_UNDER_FOW:
			return lightsUnderFow;
		}
		throw Exceptions.newUnmatchedISE(pkind);
	}

	/**
	 * @return The number of visible cells horizontally.
	 */
	public int getNumberOfHorizontalVisibleCells() {
		return bgColors.length;
	}

	/**
	 * @return The number of visible cells vertically.
	 */
	public int getNumberOfVerticalVisibleCells() {
		return bgColors.length == 0 ? 0 : bgColors[0].length;
	}

	@Override
	@GwtIncompatible
	public String toString() {
		final String EOL = System.getProperty("line.separator");
		final StringBuilder builder = new StringBuilder(256 * 256 * 16);
		builder.append("bgColors:" + EOL);
		builder.append(Grids.printAny(bgColors));
		builder.append(EOL + "fow:" + EOL);
		builder.append(Grids.printAny(fow));
		builder.append(EOL + "symColors:" + EOL);
		builder.append(Grids.printAny(symColors));
		builder.append(EOL + "symbolds:" + EOL);
		builder.append(Grids.printc(symbols));
		return builder.toString();
	}
}