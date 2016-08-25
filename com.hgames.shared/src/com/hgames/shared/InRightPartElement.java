package com.hgames.shared;

import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.Altar;
import com.hgames.shared.gridelement.Forge;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IDoorStatus;
import com.hgames.shared.gridelement.IInanimateElement.ChestState;
import com.hgames.shared.gridelement.IInanimateElement.StairOrSpecialWithCoord;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.item.ItemWithCoord;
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
		/** The kind identifying {@link IAnimateElement} */
		ANIMATE_ELEMENT,
		/** The kind identifying {@link BarrelRPE} */
		BARREL,
		/** The kind identifying {@link ChestState} */
		CHEST,
		/** The kind identifying {@link DoorRPE} */
		DOOR,
		/** The kind identifying {@link Forge} */
		FORGE,
		/** The kind identifying {@link ItemWithCoord} */
		ITEM_WITH_COORD,
		/** The kind identifying {@link StairOrSpecialWithCoord} */
		STAIR_OR_SPECIAL_WITH_COORD;
	}

	/**
	 * @author smelC
	 */
	public static class DoorRPE implements InRightPartElement {

		public final IStackedGridElements.Stack stack;
		public final boolean closed;
		public final IColor bgColor;

		public DoorRPE(IStackedGridElements.Stack stack, IColor bgColor) {
			this.stack = stack;
			final IDoorStatus ids = stack.getDoorStatus();
			assert ids.isDoor();
			this.closed = ids.requiresKey();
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
