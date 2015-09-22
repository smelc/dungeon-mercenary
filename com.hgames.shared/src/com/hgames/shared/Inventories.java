package com.hgames.shared;

import com.hgames.shared.item.Weapons;

/**
 * Utilities and shared instances of {@link Inventory}.
 * 
 * @author Clément Hurlin
 */
public class Inventories {

	public static final Inventory RAT_INVENTORY = new Inventory.Impl(Weapons.SMALL_CLAWS, 0);

}
