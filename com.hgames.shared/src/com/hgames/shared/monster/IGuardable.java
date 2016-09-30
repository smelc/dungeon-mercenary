package com.hgames.shared.monster;

import com.hgames.shared.gridelement.OnWall.ChestState;

/**
 * @author smelC
 */
public interface IGuardable {

	public GuardableKind getGuardableKind();

	/**
	 * @author smelC
	 */
	public static enum GuardableKind {
		/** The kind identifying {@link ChestState}. */
		CHEST,
		/** The kind identifying {@link GuardableCorpse} */
		CORPSE,
	}

	/**
	 * @author smelC
	 */
	public static class GuardableCorpse implements IGuardable {

		private GuardableCorpse() {

		}

		@Override
		public GuardableKind getGuardableKind() {
			return GuardableKind.CORPSE;
		}

	}

	public static final IGuardable GUARDABLE_CORPSE = new GuardableCorpse();
}
