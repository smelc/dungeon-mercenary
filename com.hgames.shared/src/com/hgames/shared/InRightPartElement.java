package com.hgames.shared;

import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.gridelement.floor.IDoor;
import com.hgames.shared.gridelement.wall.Altar;
import com.hgames.shared.gridelement.wall.Bookshelf;
import com.hgames.shared.gridelement.wall.Chest;
import com.hgames.shared.gridelement.wall.Forge;
import com.hgames.shared.gridelement.wall.ItemOnRack;
import com.hgames.shared.gridelement.wall.Stair;
import com.hgames.shared.item.Item;
import com.hgames.shared.level.BarrelKind;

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

		public final IMapCell.Floor stack;
		public final boolean closed;
		public final IColor bgColor;

		public DoorRPE(IMapCell.Floor stack, IColor bgColor) {
			this.stack = stack;
			final IDoor door = stack.getDoor();
			if (door == null) {
				Global.errLog(Tags.GAME, "Expected a door");
				this.closed = false;
			} else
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
