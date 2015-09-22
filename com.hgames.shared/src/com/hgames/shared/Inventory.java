package com.hgames.shared;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.item.IWeapon;

/**
 * @author Clément Hurlin
 * 
 * @see Inventories
 */
public interface Inventory {

	/**
	 * @return The weapon wielded in this inventory.
	 */
	public @Nullable IWeapon getWielded();

	/**
	 * @author Clément Hurlin
	 */
	public static class ImmutableSinglCellInventory implements Inventory {

		protected @Nullable IWeapon wielded;

		public ImmutableSinglCellInventory(IWeapon wielded) {
			this.wielded = wielded;
		}

		@Override
		public @Nullable IWeapon getWielded() {
			return wielded;
		}

	}

}
