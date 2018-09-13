package com.hgames.core.persistent;

import java.io.Serializable;

import squidpony.squidmath.Coord;

/**
 * Data related to the world that is saved
 * 
 * @author smelC
 */
// FIXME Ideally it should contain Save, not the other way around
public class WorldSave implements Serializable {

	/**
	 * The x coordinate. Not players-based, they are in the same location in the
	 * world.
	 */
	public int posx;
	/**
	 * The y coordinate. Not players-based, they are in the same location in the
	 * world.
	 */
	public int posy;

	private static final long serialVersionUID = 2782748920315727329L;

	public WorldSave(Coord start) {
		this.posx = start.x;
		this.posy = start.y;
	}

	@Override
	public String toString() {
		return "worldx:" + posx + ", worldy:" + posy;
	}
}
