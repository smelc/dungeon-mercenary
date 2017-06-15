package com.hgames.core.dm.panel;

import java.util.List;

import com.hgames.core.dm.InRightPartElement;

/**
 * The panel that is below the map, whose left contains the player's status; and
 * whose right contains the nearby monsters and items.
 * 
 * @author smelC
 */
public interface IStatusPanel {

	public void putPlayerPart();

	/**
	 * @param elements
	 *            The element to display. Should not contain undiscovered
	 *            ninjas!
	 */
	public void putRightPart(List<? extends InRightPartElement> elements);

	public /* @Nullable */ InRightPartElement getHighlight();
}
