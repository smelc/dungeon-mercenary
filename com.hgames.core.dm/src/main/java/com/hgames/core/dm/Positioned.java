package com.hgames.core.dm;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface Positioned extends com.hgames.rhogue.grid.Positioned {

	/**
	 * @return {@code this}' coordinates.
	 */
	public Coord toCoord();

	/**
	 * @param c
	 * @return Whether the change could be honored.
	 */
	public boolean setCoord(Coord c);

}
