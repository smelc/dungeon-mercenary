package com.hgames.shared.gridelement;

import java.io.Serializable;

import com.hgames.shared.Global;

import squidpony.SquidTags;

/**
 * Instances of this interface are immutable.
 * 
 * @author smelC
 */
public interface IDoorStatus extends Serializable {

	public boolean isDoor();

	/**
	 * @return Whether the door requires a key to be opened. Even for a closed
	 *         door, this becomes {@code false} once the door has been opened by
	 *         a player.
	 */
	public boolean requiresKey();

	/**
	 * @return The key that opens this door, if any.
	 */
	public /* @Nullable */ IKey getRequiredKey();

	/**
	 * @author smelC
	 */
	public static class Impl implements IDoorStatus {

		protected final boolean isDoor;
		protected final IKey required;

		private static final long serialVersionUID = 65495082344477697L;

		public static final IDoorStatus NO_DOOR = new IDoorStatus.Impl(false, null);

		public Impl(boolean isDoor, IKey required) {
			this.isDoor = isDoor;
			if (!isDoor && required != null) {
				Global.errLog(SquidTags.GENERATION, "Seeing a non-door cell with a key! Ignoring the key.");
				this.required = null;
			} else
				this.required = required;
		}

		@Override
		public boolean isDoor() {
			return isDoor;
		}

		@Override
		public boolean requiresKey() {
			return required != null;
		}

		@Override
		public IKey getRequiredKey() {
			return required;
		}

		@Override
		public String toString() {
			if (isDoor)
				return "Door IDoorStatus: "
						+ (required == null ? "no key required" : ("required key" + required));
			else
				return "Doorless IDoorStatus";
		}
	}

}