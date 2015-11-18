package com.hgames.shared.monster;

import com.hgames.shared.gridelement.IInanimateElement.ChestState;

/**
 * @author Clément Hurlin
 */
public interface IGuardable {

	public GuardableKind getGuardableKind();

	/**
	 * @author Clément Hurlin
	 */
	public static enum GuardableKind {
		/** The kind identifying {@link ChestState}. */
		CHEST,
		/** The kind identifying */
		CORPSE,
	}

}
