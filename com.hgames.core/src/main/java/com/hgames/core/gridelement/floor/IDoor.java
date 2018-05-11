package com.hgames.core.gridelement.floor;

import java.io.Serializable;
import java.util.Collection;

import com.hgames.core.gridelement.fiddle.Fiddled;
import com.hgames.core.gridelement.fiddle.FiddledKind;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.misc.Key;
import com.hgames.core.item.misc.MiscItem;
import com.hgames.core.status.Burnable;
import com.hgames.core.status.BurntKind;

/**
 * Instances of this interface are immutable.
 * 
 * @author smelC
 */
public interface IDoor extends Burnable, IFloorFeature, Fiddled, Serializable {

	/** @return The key that opens this door, if any. */
	public /* @Nullable */ Key<?> getKey();

	/**
	 * @param inventory
	 * @return Whether {@code this} is locked and {@code inventory} contains the
	 *         key.
	 */
	public boolean openedBy(/* @Nullable */ IInventory inventory);

	/**
	 * @return Whether the door requires a key to be opened. Even for a closed door,
	 *         this becomes {@code false} once the door has been opened by a player.
	 */
	public boolean requiresKey();

	/** @return Sets the key to open the door, or make it unlock (pass null) */
	public void setKey(/* @Nullable */ Key<?> key);

	/**
	 * @author smelC
	 */
	public static final class Impl implements IDoor {

		protected /* @Nullable */ Key<?> required;

		private static final long serialVersionUID = 65495082344477697L;

		public Impl(/* @Nullable */ Key<?> required) {
			this.required = required;
		}

		@Override
		public BurntKind getBurntKind() {
			return BurntKind.DOOR;
		}

		@Override
		public final FloorFeatureKind getFloorFeatureKind() {
			return FloorFeatureKind.DOOR;
		}

		@Override
		public Key<?> getKey() {
			return required;
		}

		@Override
		public boolean openedBy(IInventory inventory) {
			if (inventory == null)
				return false;
			if (required == null)
				return false;
			final Collection<? extends MiscItem> miscs = inventory.getMiscs();
			return miscs != null && miscs.contains(required);
		}

		@Override
		public boolean requiresKey() {
			return required != null;
		}

		@Override
		public void setKey(/* @Nullable */ Key<?> key) {
			this.required = key;
		}

		@Override
		public FGColorProviderKind getFGColorProviderKind() {
			return FGColorProviderKind.DOOR;
		}

		@Override
		public Object toFGColorProvider() {
			/* Doesn't matter, as specified kind is VANILLA_WALL */
			return this;
		}

		@Override
		public FiddledKind getFiddledKind() {
			return FiddledKind.DOOR;
		}

		@Override
		public String toString() {
			return "Door: " + (required == null ? "no key required" : ("required key" + required));
		}
	}

}