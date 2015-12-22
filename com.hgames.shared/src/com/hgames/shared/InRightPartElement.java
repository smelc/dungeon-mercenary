package com.hgames.shared;

import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IInanimateElement.ChestStateWithCoord;
import com.hgames.shared.gridelement.IInanimateElement.StairOrSpecialWithCoord;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.item.ItemWithCoord;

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
		/** The kind identifying {@link IAnimateElement} */
		ANIMATE_ELEMENT,
		/** The kind identifying {@link ChestStateWithCoord} */
		CHEST_WITH_COORD,
		/** The kind identifying {@link DoorRPE} */
		DOOR,
		/** The kind identifying {@link ItemWithCoord} */
		ITEM_WITH_COORD,
		/** The kind identifying {@link StairOrSpecialWithCoord} */
		STAIR_OR_SPECIAL_WITH_COORD;
	}

	/**
	 * @author smelC
	 */
	public static class DoorRPE implements InRightPartElement {

		/* Unused for now I know, because I don't use the door's color */
		public final IStackedGridElements.Stackable stack;

		public DoorRPE(IStackedGridElements.Stackable stack) {
			this.stack = stack;
		}

		@Override
		public RightPartKind getRightPartKind() {
			return RightPartKind.DOOR;
		}

	}
}
