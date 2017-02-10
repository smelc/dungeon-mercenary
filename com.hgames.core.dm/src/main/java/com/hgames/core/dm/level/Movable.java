package com.hgames.core.dm.level;

import java.io.Serializable;

import com.hgames.core.dm.Positioned;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.ItemNCoord;

/**
 * Stuff that can be moved on the grid and that can fall to some next level.
 * 
 * @author smelC
 */
public interface Movable extends Positioned, Serializable {

	/**
	 * @return The kind of {@code this}.
	 */
	public MovableKind getMovableKind();

	/**
	 * @author smelC
	 */
	public static enum MovableKind {
		/** The kind identifying {@link IAnimate}. */
		ANIMATE,
		/** The kind identifying {@link BarrelNCoord}. */
		BARREL,
		/** The kind identifying {@link ItemNCoord}. */
		ITEM,
	}

}
