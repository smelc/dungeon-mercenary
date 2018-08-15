package com.hgames.core.item.weapon;

import com.hgames.core.item.Item.ItemCategory;
import com.hgames.core.item.weapon.Weapon.WeaponKind;

import squidpony.squidmath.IRNG;

/**
 * Interface to obtain weapons
 * 
 * @author smelC
 */
public interface Foundry {

	public Weapon getRandomForPlayer(IRNG rng);

	public Weapon getRandomForPlayer(IRNG rng, ItemCategory c);

	public Weapon getWeapon(WeaponKind wkind, boolean clone);

}
