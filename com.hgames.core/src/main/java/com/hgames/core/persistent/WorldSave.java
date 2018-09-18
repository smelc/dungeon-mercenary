package com.hgames.core.persistent;

import java.io.Serializable;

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

	/** Data that is game specific */
	public Object gameSpecific;

	private static final long serialVersionUID = 2782748920315727329L;

	public WorldSave() {
		this.posx = -1; /* invalid */
		this.posy = -1; /* invalid */
	}

	public boolean isPovInitialized() {
		return 0 <= this.posx && 0 <= this.posy;
	}

	@Override
	public String toString() {
		return "worldx:" + posx + ", worldy:" + posy + ", gameSpecific:" + gameSpecific;
	}
}
