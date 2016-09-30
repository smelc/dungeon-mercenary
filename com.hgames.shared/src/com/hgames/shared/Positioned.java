package com.hgames.shared;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface Positioned {

	public int getX();

	public int getY();

	/**
	 * @return {@code this}' coordinates.
	 */
	public Coord toCoord();

}
