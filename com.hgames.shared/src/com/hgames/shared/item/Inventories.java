package com.hgames.shared.item;

import org.eclipse.jdt.annotation.Nullable;

/**
 * Utilities and shared instances of {@link Inventory}.
 * 
 * @author Clément Hurlin
 */
public class Inventories {

	/* 2 -> 5 damage */
	public static final Inventory GOBLIN_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(1, 4, 1)));

	/* 1 -> 4 damage */
	public static final Inventory KOBOLD_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(0, 4, 1)));

	/* 7 -> 10 damage */
	public static final Inventory ORC_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(6, 4, 1)));

	/* 1 -> 3 damage */
	public static final Inventory RAT_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(0, 3, 1)));

	public static final Inventory SKELETON_INVENTORY = GOBLIN_INVENTORY;

	public static Inventory newSingleWieldedWeaponInventory(@Nullable IWeapon weapon) {
		return new Inventory(weapon, 1, 0, 0, 0);
	}
}
