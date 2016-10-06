package com.hgames.shared.gridelement.floor;

import java.io.Serializable;

/**
 * Instances of this interface are immutable.
 * 
 * @author smelC
 */
public interface IDoor extends IFloorFeature, Serializable {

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
	public static class Impl implements IDoor {

		protected final IKey required;

		private static final long serialVersionUID = 65495082344477697L;

		public Impl(/* @Nullable */ IKey required) {
			this.required = required;
		}

		@Override
		public final FloorFeatureKind getFloorFeatureKind() {
			return FloorFeatureKind.DOOR;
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
		public FGColorProviderKind getFGColorProviderKind() {
			return FGColorProviderKind.VANILLA_WALL;
		}

		@Override
		public Object toFGColorProvider() {
			/* Doesn't matter, as specified kind is VANILLA_WALL */
			return this;
		}

		@Override
		public String toString() {
			return "Door: " + (required == null ? "no key required" : ("required key" + required));
		}
	}

}