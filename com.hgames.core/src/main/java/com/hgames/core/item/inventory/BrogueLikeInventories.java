package com.hgames.core.item.inventory;

import static com.hgames.core.item.inventory.InventoryBuilder.NB_FINGERS;

import com.hgames.core.Utils;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.armor.Armor.ArmorKind;
import com.hgames.core.item.armor.ArmorImpl;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.RingImpl;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.weapon.BrogueLikeWeapons;
import com.hgames.core.item.weapon.IWeaponDamage;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.item.weapon.WeaponImpl;
import com.hgames.core.monster.mkinds.DragonColor;
import com.hgames.core.monster.mkinds.KnightKind;

/**
 * Utilities and shared instances of {@link IInventory}.
 * 
 * @author smelC
 */
@Deprecated
public class BrogueLikeInventories {

	/* 2+1D6: 3->8 */
	private static final IWeaponDamage GHOUL_IWD = new IWeaponDamage.Dices(2, 6, 1);
	/* 1+1D4: 2->5 */
	private static final IWeaponDamage GOBLIN_IWD = new IWeaponDamage.Dices(1, 4, 1);
	/* 6+1D4: 7->10 */
	private static final IWeaponDamage ORC_IWD = new IWeaponDamage.Dices(6, 4, 1);

	public static final IInventory CHAOS_DANCER_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.newRunicsLessMonsterNoParryWeapon(ORC_IWD, false));

	public static final IInventory CHAOS_DWARF_INVENTORY = buildChaosDwarfInventory();

	public static final IInventory GHOUL_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.newSingleRunicMonsterNoParryWeapon(GHOUL_IWD, RunicKind.POISON, 2, false));

	/* 2 -> 5 damage. Serves as input to SPIDER_INVENTORY. */
	public static final IInventory GOBLIN_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.newRunicsLessMonsterNoParryWeapon(GOBLIN_IWD, false));

	public static final IInventory GOBLIN_ARCHER_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.getFreshClone(WeaponKind.BOW));

	public static final IInventory GOBLIN_ASSASSIN_INVENTORY = newTwoWieldedWeaponsInventory(
			BrogueLikeWeapons.newSingleRunicMonsterNoParryWeapon(GOBLIN_IWD, RunicKind.POISON, 5, false),
			BrogueLikeWeapons.newSingleRunicMonsterNoParryWeapon(GOBLIN_IWD, RunicKind.POISON, 5, false));

	/* 1 -> 4 damage */
	public static final IInventory KOBOLD_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(0, 4, 1), false));

	/* 1 -> 2 damage */
	public static final IInventory FAIRIES_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(0, 2, 1), false));

	public static final IInventory MASTER_OF_RATS_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.getFreshClone(WeaponKind.BOW));

	/* 9 -> 13 */
	private static final IWeaponDamage OGRE_IWD = new IWeaponDamage.Dices(8, 5, 1);

	/* 9 -> 13 */
	public static final IInventory OGRE_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.newRunicsLessMonsterNoParryWeapon(OGRE_IWD, false));
	public static final IInventory OGRE_ARTILLERYMAN_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.getFreshClone(WeaponKind.CANON));

	public static final IInventory YOUNG_VAMPIRE_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.newSingleRunicMonsterNoParryWeapon(OGRE_IWD, RunicKind.VAMPIRISM, 3, false));

	/* 7 -> 10 damage. Serves as input to SPIDER_INVENTORY. */
	public static final IInventory ORC_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.newRunicsLessMonsterNoParryWeapon(ORC_IWD, false));
	public static final IInventory ORC_CROSSBOWMAN_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.getFreshClone(WeaponKind.CROSSBOW));

	/* 1 -> 3 damage */
	public static final IInventory RAT_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.newRunicsLessMonsterNoParryWeapon(new IWeaponDamage.Dices(0, 3, 1), false));

	public static final IInventory SKELETON_INVENTORY = GOBLIN_INVENTORY;

	public static final IInventory SPIDER_EGG_INVENTORY = newEmptyInventory();

	/* 4 -> 7. Mean of goblin and orc */
	private static final IWeaponDamage SMALL_SPIDER_IWD = new IWeaponDamage.Dices(3, 4, 1);
	public static final IInventory SPIDER_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.newRunicsLessMonsterNoParryWeapon(SMALL_SPIDER_IWD, false));
	/* 4 -> 7. Mean of goblin and orc */
	public static final IInventory GREEN_SPIDER_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.newSingleRunicMonsterNoParryWeapon(ORC_IWD, RunicKind.POISON, 4, false));
	/* 4 -> 7. Mean of goblin and orc */
	public static final IInventory PINK_SPIDER_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.newSingleRunicMonsterNoParryWeapon(ORC_IWD, RunicKind.PARALYSIS, 4, false));

	/* 7 -> 10 and poison + 7 -> 10 and paralysis */
	public static final IInventory MOTHER_OF_SPIDERS_INVENTORY = newTwoWieldedWeaponsInventory(
			BrogueLikeWeapons.newSingleRunicMonsterNoParryWeapon(ORC_IWD, RunicKind.POISON, 4, false),
			BrogueLikeWeapons.newSingleRunicMonsterNoParryWeapon(ORC_IWD, RunicKind.PARALYSIS, 3, false));

	/* 7 -> 10 damage + force */
	public static final IInventory URUK_HAI_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.newSingleRunicMonsterNoParryWeapon(ORC_IWD, RunicKind.FORCE, 2, false));

	/* 9+1D6: 10->15. Used for CERBERUS_INVENTORY too */
	private static final IWeaponDamage TROLL_IWD = new IWeaponDamage.Dices(9, 6, 1);

	public static final IInventory CERBERUS_INVENTORY = newTwoWieldedWeaponsInventory(
			BrogueLikeWeapons.newSingleRunicMonsterNoParryWeapon(TROLL_IWD, RunicKind.FORCE, 4, false),
			BrogueLikeWeapons.newSingleRunicMonsterNoParryWeapon(TROLL_IWD, RunicKind.FORCE, 4, false));

	/* 24+1D26: 25->50 */
	private static final IWeaponDamage DRAGON_IWD = new IWeaponDamage.Dices(24, 26, 1);

	/* 10 -> 15 */
	public static final IInventory TROLL_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.newRunicsLessMonsterNoParryWeapon(TROLL_IWD, false));

	/* 10 -> 15 */
	public static final IInventory MOUNTAIN_TROLL_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.newSingleRunicMonsterNoParryWeapon(TROLL_IWD, RunicKind.FORCE, 4, false));

	public static final IInventory UNICORN_INVENTORY = OGRE_INVENTORY;
	public static final IInventory MUD_GOLEM_INVENTORY = ORC_INVENTORY;

	/* 4->4 */
	private static final IWeaponDamage WORM_IWD = new IWeaponDamage.Dices(4, 0, 0);
	/* 4->4 */
	public static final IInventory POISON_WORM_INVENTORY = newSingleWieldedWeaponInventory(
			BrogueLikeWeapons.newRunicsLessMonsterNoParryWeapon(WORM_IWD, false));

	public static final IInventory GREEN_BABY_DRAGON_INVENTORY = buildDragonInventory(DragonColor.GREEN, true);
	public static final IInventory BLUE_BABY_DRAGON_INVENTORY = buildDragonInventory(DragonColor.BLUE, true);
	public static final IInventory GREEN_DRAGON_INVENTORY = buildDragonInventory(DragonColor.GREEN, false);
	public static final IInventory BLUE_DRAGON_INVENTORY = buildDragonInventory(DragonColor.BLUE, false);
	public static final IInventory BLACK_DRAGON_INVENTORY = buildDragonInventory(DragonColor.BLACK, false);
	public static final IInventory RED_DRAGON_INVENTORY = buildDragonInventory(DragonColor.RED, false);
	public static final IInventory GOLD_DRAGON_INVENTORY = buildDragonInventory(DragonColor.GOLD, false);

	private static IInventory newEmptyInventory() {
		final IInventory inventory = new SimpleInventory(0, NB_FINGERS);
		return inventory;
	}

	private static IInventory newSingleWieldedWeaponInventory(Weapon weapon) {
		final IInventory inventory = new SimpleInventory(1, NB_FINGERS);
		/* This makes it wielded */
		final InventoryAddResult iar = inventory.add(weapon);
		assert iar.added() && iar.equipped();
		return inventory;
	}

	private static IInventory newTwoWieldedWeaponsInventory(Weapon w1, Weapon w2) {
		final IInventory inventory = new SimpleInventory(2, NB_FINGERS);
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

	private static IInventory buildChaosDwarfInventory() {
		final InventoryBuilder inventory = InventoryBuilder.create();
		inventory.addWeapon(BrogueLikeWeapons.getFreshClone(WeaponKind.MUSKET));
		inventory.addArmor(ArmorImpl.create(ArmorKind.BANDED_MAIL));
		return inventory.buildSimpleTight();
	}

	private static IInventory buildDragonInventory(DragonColor color, boolean baby) {
		final IWeaponDamage iwd = baby ? ORC_IWD : DRAGON_IWD;
		final RunicKind rk = color.toRunic();
		if (rk == null)
			return newSingleWieldedWeaponInventory(BrogueLikeWeapons.newRunicsLessMonsterNoParryWeapon(iwd, false));
		else
			return newSingleWieldedWeaponInventory(
					BrogueLikeWeapons.newSingleRunicMonsterNoParryWeapon(iwd, color.toRunic(), 3, false));
	}

	public static IInventory getLichInventory() {
		final InventoryBuilder inventory = InventoryBuilder.create();
		final Weapon weapon = BrogueLikeWeapons.newRunicsLessMonsterNoParryWeapon(OGRE_IWD, false);
		inventory.addWeapon(weapon);
		inventory.addPotion(Potion.MANY_COLORS);
		inventory.addRing(new RingImpl(RingKind.SIGHT, 4, false));
		return inventory.buildSimpleTight();
	}

	public static IInventory getPinkArcherInventory() {
		final InventoryBuilder inventory = InventoryBuilder.create();
		Weapon weapon = BrogueLikeWeapons.getFreshClone(WeaponKind.LONG_BOW);
		weapon = weapon.addToRunicKindLevel(RunicKind.FORCE, 5);
		inventory.addWeapon(weapon);
		inventory.addRing(new RingImpl(RingKind.SIGHT, 4, false));
		return inventory.buildSimpleTight();
	}

	public static IInventory getDragonInventory(DragonColor color, boolean baby) {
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

	public static IInventory getDeathMageInventory() {
		final InventoryBuilder inventory = InventoryBuilder.create();
		inventory.addWeapon(WeaponImpl.create(WeaponKind.MONSTER_ONLY, BrogueLikeInventories.GOBLIN_IWD));
		inventory.addBomb(BombKind.POISON);
		inventory.addPotion(Potion.MANY_COLORS);
		inventory.addPotion(Potion.NEGATION);
		return inventory.buildSimpleTight();
	}

	public static IInventory getGoblinLordInventory(boolean kingOrQueen) {
		final InventoryBuilder inventory = InventoryBuilder.create();
		final int multiplier = kingOrQueen ? 3 : 2;
		inventory.addWeapon(WeaponImpl.create(WeaponKind.MONSTER_ONLY, GOBLIN_IWD.multiply(multiplier)));
		inventory.addPotion(Potion.HEALTH);
		if (kingOrQueen)
			inventory.addPotion(Potion.FURY);
		return inventory.buildSimpleTight();
	}

	public static IInventory getGoblinMechanicInventory() {
		final InventoryBuilder inventory = InventoryBuilder.create();
		inventory.addWeapon(WeaponImpl.create(WeaponKind.MONSTER_ONLY, GOBLIN_IWD));
		inventory.addBomb(BombKind.POISON);
		return inventory.buildSimpleTight();
	}

	public static IInventory getKnightInventory(KnightKind kk) {
		final InventoryBuilder inventory = InventoryBuilder.create();
		final IWeaponDamage iwd = BrogueLikeInventories.ORC_IWD;
		switch (kk) {
		case BLUE:
			Weapon weapon = WeaponImpl.create(WeaponKind.MONSTER_ONLY, iwd);
			weapon = weapon.addToRunicKindLevel(RunicKind.LIGHTNING, 2);
			inventory.addWeapon(weapon);
			break;
		case VANILLA:
			inventory.addWeapon(WeaponImpl.create(WeaponKind.MONSTER_ONLY, iwd));
			break;
		}
		// As in Class.{*_KNIGHT}
		inventory.addArmor(ArmorImpl.create(ArmorKind.BANDED_MAIL));
		inventory.addRing(new RingImpl(RingKind.TOUGHNESS, 1, false));
		inventory.addPotion(Potion.HEALTH);
		return inventory.buildSimpleTight();
	}

	public static IInventory getBountyHuntressInventory() {
		final InventoryBuilder inventory = InventoryBuilder.create();
		inventory.addWeapon(WeaponImpl.create(WeaponKind.MONSTER_ONLY, SMALL_SPIDER_IWD));
		inventory.addWeapon(WeaponImpl.create(WeaponKind.MONSTER_ONLY, SMALL_SPIDER_IWD));
		inventory.addArmor(ArmorImpl.create(ArmorKind.LEATHER));
		inventory.addPotion(Potion.FURY);
		return inventory.buildSimpleTight();
	}
}
