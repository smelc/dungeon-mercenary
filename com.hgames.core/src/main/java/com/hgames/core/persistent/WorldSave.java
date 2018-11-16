package com.hgames.core.persistent;

import java.io.Serializable;

import com.hgames.core.Global;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.rhogue.Tags;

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

	/** The inventory of the player when it entered the last dungeon (for restoring if he dies) */
	public IInventory playerInvRestore;
	/** The player's full health (because can be changed by life pot) */
	public short playerFullHealthRestore;
	/** Whether the player had drank a stone heart pot */
	public boolean playerStoneHeartPotRestore;

	/** Data that is game specific. An instance of RVEWorldSave for RVE */
	public Object gameSpecific;

	/** Cells of the world map that have been seen */
	private /* @ NUllable */ boolean[][] known;

	private static final long serialVersionUID = 2782748920315727329L;

	public WorldSave() {
		this.posx = -1; /* invalid */
		this.posy = -1; /* invalid */
	}

	public boolean setKnown(int x, int y, int width, int height) {
		if (width <= x) {
			Global.errLog(Tags.GAME, "OOB x access in world map initialization: " + x);
			return false;
		}
		if (height <= y) {
			Global.errLog(Tags.GAME, "OOB y access in world map initialization: " + y);
			return false;
		}
		if (known == null)
			known = new boolean[width][height];
		known[x][y] = true;
		return true;
	}

	public boolean isKnown(int x, int y) {
		if (known == null)
			return false;
		if (known.length <= x) {
			Global.errLog(Tags.GAME, "OOB x access in world map: " + x);
			return false;
		}
		final boolean[] ys = known[x];
		if (ys.length <= y) {
			Global.errLog(Tags.GAME, "OOB y access in world map: " + y);
			return false;
		}
		return ys[y];
	}

	public boolean isPovInitialized() {
		return 0 <= this.posx && 0 <= this.posy;
	}

	@Override
	public String toString() {
		return "worldx:" + posx + ", worldy:" + posy + ", gameSpecific:" + gameSpecific;
	}
}
