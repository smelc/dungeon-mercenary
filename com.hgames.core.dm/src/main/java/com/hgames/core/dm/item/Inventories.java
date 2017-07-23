package com.hgames.core.dm.item;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.armor.Armor.ArmorKind;
import com.hgames.core.dm.item.armor.ArmorImpl;
import com.hgames.core.dm.item.inventory.InventoryBuilder;
import com.hgames.core.dm.item.potion.Potion.PotionKind;
import com.hgames.core.dm.item.ring.RingImpl;
import com.hgames.core.dm.item.ring.RingKind;
import com.hgames.core.dm.item.weapon.IWeaponDamage;
import com.hgames.core.dm.item.weapon.Weapon;
import com.hgames.core.dm.item.weapon.Weapon.WeaponKind;
import com.hgames.core.dm.item.weapon.WeaponImpl;
import com.hgames.core.dm.item.weapon.Weapons;
import com.hgames.core.dm.monster.DragonColor;

import squidpony.squidmath.RNG;

/**
 * Utilities and shared instances of {@link Inventory}.
 * 
 * @author smelC
 */
// FIXME MOVE ME in inventory package
public class Inventories {

	private static final IWeaponDamage GOBLIN_IWD = new IWeaponDamage.Dices(1, 4, 1);
	/* 7 -> 10 */
	private static final IWeaponDamage ORC_IWD = new IWeaponDamage.Dices(6, 4, 1);

	public static final Inventory CHAOS_DANCER_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(ORC_IWD, false));

	/* 2 -> 5 damage. Serves as input to SPIDER_INVENTORY. */
	public static final Inventory GOBLIN_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(GOBLIN_IWD, false));

	public static final Inventory GOBLIN_ASSASSIN_INVENTORY = newTwoWieldedWeaponsInventory(
			Weapons.newSingleRunicMonsterNoParryWeapon(GOBLIN_IWD, RunicKind.POISON, 5, false),
			Weapons.newSingleRunicMonsterNoParryWeapon(GOBLIN_IWD, RunicKind.POISON, 5, false));

	/* 1 -> 4 damage */
	public static final Inventory KOBOLD_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(0, 4, 1), false));

	/* 1 -> 2 damage */
	public static final Inventory CHAOS_FAIRY_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(0, 2, 1), false));

	/* 9 -> 13 */
	private static final IWeaponDamage OGRE_IWD = new IWeaponDamage.Dices(8, 5, 1);

	/* 9 -> 13 */
	public static final Inventory OGRE_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(OGRE_IWD, false));

	public static final Inventory YOUNG_VAMPIRE_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newSingleRunicMonsterNoParryWeapon(OGRE_IWD, RunicKind.VAMPIRISM, 3, false));

	/* 7 -> 10 damage. Serves as input to SPIDER_INVENTORY. */
	public static final Inventory ORC_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(ORC_IWD, false));

	/* 1 -> 3 damage */
	public static final Inventory RAT_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(0, 3, 1), false));

	public static final Inventory SKELETON_INVENTORY = GOBLIN_INVENTORY;

	/* 4 -> 7. Mean of goblin and orc */
	public static final Inventory SPIDER_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(3, 4, 1), false));

	/* 7 -> 10 damage + force */
	public static final Inventory URUK_HAI_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newSingleRunicMonsterNoParryWeapon(ORC_IWD, RunicKind.FORCE, 2, false));

	/* 10 -> 15 */
	private static final IWeaponDamage TROLL_IWD = new IWeaponDamage.Dices(9, 6, 1);

	/* 25 -> 50 */
	private static final IWeaponDamage DRAGON_IWD = new IWeaponDamage.Dices(24, 26, 1);

	/* 10 -> 15 */
	public static final Inventory TROLL_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(TROLL_IWD, false));

	/* 10 -> 15 */
	public static final Inventory MOUNTAIN_TROLL_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newSingleRunicMonsterNoParryWeapon(TROLL_IWD, RunicKind.FORCE, 4, false));

	public static final Inventory MUD_GOLEM_INVENTORY = ORC_INVENTORY;

	public static final Inventory GREEN_BABY_DRAGON_INVENTORY = buildDragonInventory(DragonColor.GREEN, true);
	public static final Inventory BLUE_BABY_DRAGON_INVENTORY = buildDragonInventory(DragonColor.BLUE, true);
	public static final Inventory GREEN_DRAGON_INVENTORY = buildDragonInventory(DragonColor.GREEN, false);
	public static final Inventory BLUE_DRAGON_INVENTORY = buildDragonInventory(DragonColor.BLUE, false);
	public static final Inventory BLACK_DRAGON_INVENTORY = buildDragonInventory(DragonColor.BLACK, false);
	public static final Inventory RED_DRAGON_INVENTORY = buildDragonInventory(DragonColor.RED, false);
	public static final Inventory GOLD_DRAGON_INVENTORY = buildDragonInventory(DragonColor.GOLD, false);

	private static Inventory newSingleWieldedWeaponInventory(Weapon weapon) {
		final Inventory inventory = new Inventory(1, 0, 0, 0, 0, 0, 0, 0, 0);
		/* This makes it wielded */
		final InventoryAddResult iar = inventory.add(weapon);
		assert iar.added() && iar.equipped();
		return inventory;
	}

	private static Inventory newTwoWieldedWeaponsInventory(Weapon w1, Weapon w2) {
		final Inventory inventory = new Inventory(2, 0, 0, 0, 0, 0, 0, 0, 0);
		{
			final InventoryAddResult iar = inventory.add(w1);
			assert iar.added() && iar.equipped();
		}
		{
			final InventoryAddResult iar = inventory.add(w2);
			assert iar.added() && iar.equipped();
		}
		return inventory;
	}

	private static Inventory buildDragonInventory(DragonColor color, boolean baby) {
		final IWeaponDamage iwd = baby ? ORC_IWD : DRAGON_IWD;
		final RunicKind rk = color.toRunic();
		if (rk == null)
			return newSingleWieldedWeaponInventory(Weapons.newRunicsLessMonsterNoParryWeapon(iwd, false));
		else
			return newSingleWieldedWeaponInventory(
					Weapons.newSingleRunicMonsterNoParryWeapon(iwd, color.toRunic(), 3, false));

	}

	public static Inventory getDragonInventory(DragonColor color, boolean baby) {
		switch (color) {
		case GREEN:
			return baby ? GREEN_BABY_DRAGON_INVENTORY : GREEN_DRAGON_INVENTORY;
		case BLUE:
			return baby ? BLUE_BABY_DRAGON_INVENTORY : BLUE_DRAGON_INVENTORY;
		case BLACK:
			return baby ? null : BLACK_DRAGON_INVENTORY;
		case RED:
			return baby ? null : RED_DRAGON_INVENTORY;
		case GOLD:
			return baby ? null : GOLD_DRAGON_INVENTORY;
		}
		throw Utils.newUnmatchedISE(color);
	}

	public static Inventory getKnightInventory(RNG stable) {
		final InventoryBuilder inventory = InventoryBuilder.create();
		inventory.addWeapon(WeaponImpl.create(WeaponKind.MONSTER_ONLY, Inventories.ORC_IWD));
		// As in Class.{*_KNIGHT}
		inventory.addArmor(ArmorImpl.create(ArmorKind.BANDED_MAIL));
		inventory.addRing(new RingImpl(RingKind.TOUGHNESS, 1, false));
		if (stable != null && stable.nextBoolean())
			inventory.addPotion(PotionKind.HEALTH);
		return inventory.build();
	}
}
