package com.hgames.core;

import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell.Wall;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.gridelement.wall.Altar;
import com.hgames.core.gridelement.wall.Bookshelf;
import com.hgames.core.gridelement.wall.Chest;
import com.hgames.core.gridelement.wall.Forge;
import com.hgames.core.gridelement.wall.ItemOnRack;
import com.hgames.core.gridelement.wall.Stair;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.gridelement.wall.TextNote;
import com.hgames.core.item.Item;
import com.hgames.core.level.BarrelKind;
import com.hgames.lib.color.IColor;

import squidpony.squidmath.Coord;

/**
 * An element that can be displayed in the right part of the status panel.
 * Because such elements are stored in maps, there references should be constant
 * over time ({@link IAnimate}, {@link Wall}, {@link Item}) or they should have
 * adequate {@link Object#equals(Object)} and {@link Object#hashCode()} methods.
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
		STAIR,
		/** The kind identifying {@link Statue} */
		STATUE,
		/** The kind identifying {@link TextNote} */
		TEXT_NOTE;
	}

	/**
	 * @author smelC
	 */
	public static final class DoorRPE implements InRightPartElement {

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

		@Override
		public int hashCode() {
			final int prime = 31;
			int result = 1;
			result = prime * result + ((door == null) ? 0 : door.hashCode());
			return result;
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null)
				return false;
			if (getClass() != obj.getClass())
				return false;
			DoorRPE other = (DoorRPE) obj;
			if (door == null) {
				if (other.door != null)
					return false;
			} else if (!door.equals(other.door))
				return false;
			return true;
		}

	}

	/**
	 * @author smelC
	 */
	public static final class BarrelRPE extends TAndCoord<BarrelKind> implements InRightPartElement, IFGColorProvider {

		public BarrelRPE(BarrelKind t, Coord coord) {
			super(t, coord);
		}

		@Override
		public final RightPartKind getRightPartKind() {
			return RightPartKind.BARREL;
		}

		@Override
		public FGColorProviderKind getFGColorProviderKind() {
			return FGColorProviderKind.BARREL;
		}

		@Override
		public Object toFGColorProvider() {
			return t;
		}

		@Override
		public int hashCode() {
			final int prime = 31;
			int result = 1;
			result = prime * result + ((coord == null) ? 0 : coord.hashCode());
			result = prime * result + ((t == null) ? 0 : t.hashCode());
			return result;
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null)
				return false;
			if (getClass() != obj.getClass())
				return false;
			final BarrelRPE other = (BarrelRPE) obj;
			if (coord == null) {
				if (other.coord != null)
					return false;
			} else if (!coord.equals(other.coord))
				return false;
			if (t == null) {
				if (other.t != null)
					return false;
			} else if (!t.equals(other.t))
				return false;
			return true;
		}

	}
}
