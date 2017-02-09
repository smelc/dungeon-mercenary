package com.hgames.shared.level;

import java.io.Serializable;

import com.hgames.shared.Positioned;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.ItemNCoord;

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
