package com.hgames.shared;

import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IInanimateElement.ChestStateWithCoord;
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
		/** The kind identifying {@link ItemWithCoord} */
		ITEM_WITH_COORD;
	}

}
