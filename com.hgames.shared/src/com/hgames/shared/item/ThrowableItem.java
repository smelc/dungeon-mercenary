package com.hgames.shared.item;

/**
 * @author smelC
 */
public interface ThrowableItem extends Item {

	public TIKind getThrowableItemKind();

	/**
	 * @author smelC
	 */
	public enum TIKind {
		BOMB, POTION,
	}

}
