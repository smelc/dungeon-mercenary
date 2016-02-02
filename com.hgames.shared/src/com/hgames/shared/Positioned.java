package com.hgames.shared;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface Positioned {

	/**
	 * @return {@code this}' coordinates.
	 */
	public Coord toCoord();

}
