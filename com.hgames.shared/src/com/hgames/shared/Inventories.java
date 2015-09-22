package com.hgames.shared;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Weapons;

/**
 * Utilities and shared instances of {@link Inventory}.
 * 
 * @author Clément Hurlin
 */
public class Inventories {

	public static final Inventory RAT_INVENTORY = new Inventory() {
		@Override
		public @Nullable IWeapon getWielded() {
			return Weapons.SMALL_CLAWS;
		}
	};

}
