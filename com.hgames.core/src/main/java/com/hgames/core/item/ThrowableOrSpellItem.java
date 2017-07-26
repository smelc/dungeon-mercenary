package com.hgames.core.item;

/**
 * @author smelC
 */
public interface ThrowableOrSpellItem extends Item {

	public ToSIKind getThrowableItemKind();

	/**
	 * @author smelC
	 */
	public enum ToSIKind {
		BOMB, POTION, SPELL,
	}

}
