package com.hgames.core.item.inventory;

import com.hgames.core.Utils;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.armor.Armor.ArmorKind;
import com.hgames.core.item.armor.ArmorImpl;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.RingImpl;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.weapon.IWeaponDamage;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.item.weapon.WeaponImpl;
import com.hgames.core.item.weapon.Weapons;
import com.hgames.core.monster.DragonColor;

import squidpony.squidmath.RNG;

/**
 * Utilities and shared instances of {@link InventoryWithParts}.
 * 
 * @author smelC
 */
public class Inventories {

	private static final IWeaponDamage GOBLIN_IWD = new IWeaponDamage.Dices(1, 4, 1);
	/* 7 -> 10 */
	private static final IWeaponDamage ORC_IWD = new IWeaponDamage.Dices(6, 4, 1);

	public static final InventoryWithParts CHAOS_DANCER_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(ORC_IWD, false));

	/* 2 -> 5 damage. Serves as input to SPIDER_INVENTORY. */
	public static final InventoryWithParts GOBLIN_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(GOBLIN_IWD, false));

	public static final InventoryWithParts GOBLIN_ASSASSIN_INVENTORY = newTwoWieldedWeaponsInventory(
			Weapons.newSingleRunicMonsterNoParryWeapon(GOBLIN_IWD, RunicKind.POISON, 5, false),
			Weapons.newSingleRunicMonsterNoParryWeapon(GOBLIN_IWD, RunicKind.POISON, 5, false));

	/* 1 -> 4 damage */
	public static final InventoryWithParts KOBOLD_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(0, 4, 1), false));

	/* 1 -> 2 damage */
	public static final InventoryWithParts CHAOS_FAIRY_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(0, 2, 1), false));

	/* 9 -> 13 */
	private static final IWeaponDamage OGRE_IWD = new IWeaponDamage.Dices(8, 5, 1);

	/* 9 -> 13 */
	public static final InventoryWithParts OGRE_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(OGRE_IWD, false));

	public static final InventoryWithParts YOUNG_VAMPIRE_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newSingleRunicMonsterNoParryWeapon(OGRE_IWD, RunicKind.VAMPIRISM, 3, false));

	/* 7 -> 10 damage. Serves as input to SPIDER_INVENTORY. */
	public static final InventoryWithParts ORC_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(ORC_IWD, false));

	/* 1 -> 3 damage */
	public static final InventoryWithParts RAT_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(0, 3, 1), false));

	public static final InventoryWithParts SKELETON_INVENTORY = GOBLIN_INVENTORY;

	/* 4 -> 7. Mean of goblin and orc */
	public static final InventoryWithParts SPIDER_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(3, 4, 1), false));

	/* 7 -> 10 damage + force */
	public static final InventoryWithParts URUK_HAI_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newSingleRunicMonsterNoParryWeapon(ORC_IWD, RunicKind.FORCE, 2, false));

	/* 10 -> 15 */
	private static final IWeaponDamage TROLL_IWD = new IWeaponDamage.Dices(9, 6, 1);

	/* 25 -> 50 */
	private static final IWeaponDamage DRAGON_IWD = new IWeaponDamage.Dices(24, 26, 1);

	/* 10 -> 15 */
	public static final InventoryWithParts TROLL_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newRunicsLessMonsterNoParryWeapon(TROLL_IWD, false));

	/* 10 -> 15 */
	public static final InventoryWithParts MOUNTAIN_TROLL_INVENTORY = newSingleWieldedWeaponInventory(
			Weapons.newSingleRunicMonsterNoParryWeapon(TROLL_IWD, RunicKind.FORCE, 4, false));

	public static final InventoryWithParts MUD_GOLEM_INVENTORY = ORC_INVENTORY;

	public static final InventoryWithParts GREEN_BABY_DRAGON_INVENTORY = buildDragonInventory(DragonColor.GREEN, true);
	public static final InventoryWithParts BLUE_BABY_DRAGON_INVENTORY = buildDragonInventory(DragonColor.BLUE, true);
	public static final InventoryWithParts GREEN_DRAGON_INVENTORY = buildDragonInventory(DragonColor.GREEN, false);
	public static final InventoryWithParts BLUE_DRAGON_INVENTORY = buildDragonInventory(DragonColor.BLUE, false);
	public static final InventoryWithParts BLACK_DRAGON_INVENTORY = buildDragonInventory(DragonColor.BLACK, false);
	public static final InventoryWithParts RED_DRAGON_INVENTORY = buildDragonInventory(DragonColor.RED, false);
	public static final InventoryWithParts GOLD_DRAGON_INVENTORY = buildDragonInventory(DragonColor.GOLD, false);

	private static InventoryWithParts newSingleWieldedWeaponInventory(Weapon weapon) {
		final InventoryWithParts inventory = new InventoryWithParts(1, 0, 0, 0, 0, 0, 0, 0, 0);
		/* This makes it wielded */
		final InventoryAddResult iar = inventory.add(weapon);
		assert iar.added() && iar.equipped();
		return inventory;
	}

	private static InventoryWithParts newTwoWieldedWeaponsInventory(Weapon w1, Weapon w2) {
		final InventoryWithParts inventory = new InventoryWithParts(2, 0, 0, 0, 0, 0, 0, 0, 0);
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

	private static InventoryWithParts buildDragonInventory(DragonColor color, boolean baby) {
		final IWeaponDamage iwd = baby ? ORC_IWD : DRAGON_IWD;
		final RunicKind rk = color.toRunic();
		if (rk == null)
			return newSingleWieldedWeaponInventory(Weapons.newRunicsLessMonsterNoParryWeapon(iwd, false));
		else
			return newSingleWieldedWeaponInventory(
					Weapons.newSingleRunicMonsterNoParryWeapon(iwd, color.toRunic(), 3, false));

	}

	public static InventoryWithParts getDragonInventory(DragonColor color, boolean baby) {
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

	public static InventoryWithParts getKnightInventory(RNG stable) {
		final InventoryBuilder inventory = InventoryBuilder.create();
		inventory.addWeapon(WeaponImpl.create(WeaponKind.MONSTER_ONLY, Inventories.ORC_IWD));
		// As in Class.{*_KNIGHT}
		inventory.addArmor(ArmorImpl.create(ArmorKind.BANDED_MAIL));
		inventory.addRing(new RingImpl(RingKind.TOUGHNESS, 1, false));
		if (stable != null && stable.nextBoolean())
			inventory.addPotion(Potion.HEALTH);
		return inventory.build();
	}
}
