package com.hgames.core.item;

/**
 * Items that can be thrown or can do something from a distance.
 * 
 * @author smelC
 */
public interface DistanceItem extends Item {

	public ToDistanceItemKind getDistanceItemKind();

	/**
	 * @author smelC
	 */
	public enum ToDistanceItemKind {
		BOMB, POTION, SPELL,
	}

}
