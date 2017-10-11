package com.hgames.core.grid;

import com.hgames.rhogue.grid.DoerInACenteredRectangle;
import com.hgames.rhogue.grid.Positioned;
import com.hgames.rhogue.lighting.ILightSource;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public abstract class LightingSetter extends DoerInACenteredRectangle {

	protected ILightSource source;

	/**
	 * @param src
	 * @param w
	 * @param h
	 */
	public <T extends ILightSource & Positioned> void init(T src, int w, int h) {
		this.source = src;
		final Coord c = Coord.get(src.getX(), src.getY());
		super.init(c, w, h);
	}

}
