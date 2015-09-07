package com.hgames.shared;

import com.hgames.shared.item.IWeapon;

/**
 * @author Clément Hurlin
 */
public interface Inventory {

	/**
	 * @return The weapon wielded in this inventory.
	 */
	public IWeapon getWielded();

}
