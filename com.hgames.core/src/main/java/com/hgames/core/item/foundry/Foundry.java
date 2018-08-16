package com.hgames.core.item.foundry;

import com.hgames.core.item.Item.ItemCategory;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.armor.Armor.ArmorKind;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.WeaponKind;

import squidpony.squidmath.IRNG;

/**
 * Interface to obtain items
 * 
 * @author smelC
 */
public interface Foundry {

	public Armor getArmor(ArmorKind kind, boolean clone);

	public Weapon getRandomForPlayer(IRNG rng);

	public Weapon getRandomForPlayer(IRNG rng, ItemCategory c);

	public Weapon getWeapon(WeaponKind wkind, boolean clone);

}
