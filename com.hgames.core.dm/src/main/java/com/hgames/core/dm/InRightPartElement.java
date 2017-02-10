package com.hgames.core.dm;

import com.hgames.core.dm.color.IColor;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.floor.IDoor;
import com.hgames.core.dm.gridelement.wall.Altar;
import com.hgames.core.dm.gridelement.wall.Bookshelf;
import com.hgames.core.dm.gridelement.wall.Chest;
import com.hgames.core.dm.gridelement.wall.Forge;
import com.hgames.core.dm.gridelement.wall.ItemOnRack;
import com.hgames.core.dm.gridelement.wall.Stair;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.level.BarrelKind;

import squidpony.squidmath.Coord;

/**
 * An element that can be displayed in the right part of the status panel.
 * 
 * @author smelC
 */
public interface InRightPartElement {

	public RightPartKind getRightPartKind();

	/**
	 * @author smelC
	 */
	public static enum RightPartKind {
		/** The kind identifying {@link Altar} */
		ALTAR,
		/** The kind identifying {@link IAnimate} */
		ANIMATE_ELEMENT,
		/** The kind identifying {@link BarrelRPE} */
		BARREL,
		/** The kind identifying {@link Bookshelf} */
		BOOKSHELF,
		/** The kind identifying {@link Chest} */
		CHEST,
		/** The kind identifying {@link DoorRPE} */
		DOOR,
		/** The kind identifying {@link Forge} */
		FORGE,
		/** The kind identifying {@link ItemOnRack} */
		ITEM_ON_RACK,
		/** The kind identifying {@link Item} */
		ITEM,
		/** The kind identifying {@link Stair} */
		STAIR;
	}

	/**
	 * @author smelC
	 */
	public static class DoorRPE implements InRightPartElement {

		public final IDoor door;
		public final boolean closed;
		public final IColor bgColor;

		public DoorRPE(IDoor door, IColor bgColor) {
			this.door = door;
			this.closed = door.requiresKey();
			this.bgColor = bgColor;
		}

		@Override
		public RightPartKind getRightPartKind() {
			return RightPartKind.DOOR;
		}

	}

	/**
	 * @author smelC
	 */
	public static final class BarrelRPE extends TAndCoord<BarrelKind> implements InRightPartElement {

		public BarrelRPE(BarrelKind t, Coord coord) {
			super(t, coord);
		}

		@Override
		public final RightPartKind getRightPartKind() {
			return RightPartKind.BARREL;
		}

	}
}
