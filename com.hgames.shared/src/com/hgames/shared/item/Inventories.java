package com.hgames.shared.item;

import com.hgames.shared.item.IRunic.RunicKind;

/**
 * Utilities and shared instances of {@link Inventory}.
 * 
 * @author smelC
 */
public class Inventories {

	/* 2 -> 5 damage. Serves as input to SPIDER_INVENTORY. */
	public static final Inventory GOBLIN_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(1, 4, 1), false));

	/* 1 -> 4 damage */
	public static final Inventory KOBOLD_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(0, 4, 1), false));

	/* 7 -> 10 damage. Serves as input to SPIDER_INVENTORY. */
	public static final Inventory ORC_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(6, 4, 1), false));

	/* 1 -> 3 damage */
	public static final Inventory RAT_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(0, 3, 1), false));

	public static final Inventory SKELETON_INVENTORY = GOBLIN_INVENTORY;

	/* 4 -> 7. Mean of goblin and orc */
	public static final Inventory SPIDER_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(3, 4, 1), false));

	/* 7 -> 10 damage + force */
	public static final Inventory URUK_HAI_INVENTORY = newSingleWieldedWeaponInventory(Weapons
			.newSingleRunicMonsterNoParryWeapon(new IWeaponDamage.Dices(6, 4, 1), RunicKind.FORCE, 1, false));

	public static final Inventory MUD_GOLEM_INVENTORY = ORC_INVENTORY;

	private static Inventory newSingleWieldedWeaponInventory(/* @Nullable */IWeapon weapon) {
		final Inventory inventory = new Inventory(1, 0, 0, 0, 0);
		/* This makes it wielded */
		final InventoryAddResult iar = inventory.add(weapon);
		assert iar.added() && iar.equipped();
		return inventory;
	}
}
