package com.hgames.shared.item;

/**
 * @author smelC
 */
// FIXME CH Rename me
public interface ThrowableItem extends Item {

	public TIKind getThrowableItemKind();

	/**
	 * @author smelC
	 */
	public enum TIKind {
		BOMB, POTION, SPELL,
	}

}
