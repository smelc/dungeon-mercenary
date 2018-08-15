package com.hgames.core.player;

import java.util.List;

import com.hgames.core.Utils;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunic.SlayingKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.armor.Armor.ArmorKind;
import com.hgames.core.item.armor.ArmorImpl;
import com.hgames.core.item.ring.RingImpl;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.shield.Shield.ShieldKind;
import com.hgames.core.item.shield.ShieldImpl;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.spell.SpellImpl;
import com.hgames.core.item.weapon.Foundry;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.WeaponKind;

public enum Class {
	ASSASSIN, BARBARIAN, CONJUROR_OF_CHEAP_TRICKS, DRAGONIST, ELEMENTS_CONJUROR, FILTH_ASSASSIN, FILTH_MAGE, KNIGHT, MAGE_WANNABE, UNDEAD_COMMANDER, NECROMANCER, OPTIMIST, PALADIN, PRIEST, SLAYER, SOUTHERN_KNIGHT, TOURIST, VAMPIRE;

	private static final int FILTH_POISON_LEVEL = 4;

	/**
	 * Make {@code this} class contribute its objects to {@code acc}.
	 * 
	 * @param acc
	 */
	public void addItems(Foundry foundry, List<Item> acc) {
		switch (this) {
		case ASSASSIN: {
			Weapon w1 = foundry.getWeapon(WeaponKind.DAGGER, true);
			w1 = w1.addToRunicKindLevel(RunicKind.QUIETUS, 1);
			acc.add(w1);
			acc.add(new RingImpl(RingKind.DEXTERITY, 1, false));
			return;
		}
		case BARBARIAN:
			acc.add(foundry.getWeapon(WeaponKind.AXE, true));
			return;
		case CONJUROR_OF_CHEAP_TRICKS:
			TOURIST.addItems(foundry, acc);
			acc.add(SpellImpl.newSpellForItemPlacement(SpellKind.FORCE));
			acc.add(SpellImpl.newSpellForItemPlacement(SpellKind.TELEPORTATION));
			acc.add(new RingImpl(RingKind.AWARENESS, 2, false));
			return;
		case DRAGONIST:
			TOURIST.addItems(foundry, acc);
			acc.add(SpellImpl.newSpellForItemPlacement(SpellKind.DRAGON_BREATH));
			return;
		case OPTIMIST:
			acc.add(foundry.getWeapon(WeaponKind.DAGGER, true));
			acc.add(new ArmorImpl(ArmorKind.LEATHER, null, false));
			return;
		case ELEMENTS_CONJUROR:
			TOURIST.addItems(foundry, acc);
			acc.add(SpellImpl.newSpellForItemPlacement(SpellKind.FIREBOLT));
			acc.add(SpellImpl.newSpellForItemPlacement(SpellKind.LIGHTNING));
			return;
		case FILTH_ASSASSIN: {
			Weapon w = foundry.getWeapon(WeaponKind.DAGGER, true);
			w = w.addToRunicKindLevel(RunicKind.POISON, FILTH_POISON_LEVEL);
			acc.add(w);
			acc.add(new RingImpl(RingKind.SIGHT, 1, false));
			return;
		}
		case FILTH_MAGE:
			TOURIST.addItems(foundry, acc);
			/* Because spells start at +1 */
			acc.add(new SpellImpl(FILTH_POISON_LEVEL - 1, SpellKind.POISON, false));
			return;
		case MAGE_WANNABE:
			TOURIST.addItems(foundry, acc);
			acc.add(SpellImpl.newSpellForItemPlacement(SpellKind.SLOWNESS));
			acc.add(SpellImpl.newSpellForItemPlacement(null));
			acc.add(SpellImpl.newSpellForItemPlacement(null));
			acc.add(SpellImpl.newSpellForItemPlacement(null));
			return;
		case KNIGHT:
			acc.add(foundry.getWeapon(WeaponKind.SWORD, true));
			// As in Inventories.getKnighInventory()
			acc.add(new ArmorImpl(ArmorKind.BANDED_MAIL, null, false));
			acc.add(new RingImpl(RingKind.TOUGHNESS, 1, false));
			return;
		case UNDEAD_COMMANDER:
			TOURIST.addItems(foundry, acc);
			acc.add(SpellImpl.newSpellForItemPlacement(SpellKind.RAISE_SKELETON));
			acc.add(SpellImpl.newSpellForItemPlacement(SpellKind.PROTECTION));
			return;
		case PRIEST:
			TOURIST.addItems(foundry, acc);
			acc.add(SpellImpl.newSpellForItemPlacement(SpellKind.HEALTH));
			acc.add(SpellImpl.newSpellForItemPlacement(SpellKind.PROTECTION));
			return;
		case NECROMANCER:
			TOURIST.addItems(foundry, acc);
			acc.add(SpellImpl.newSpellForItemPlacement(SpellKind.RAISE_SKELETON));
			acc.add(SpellImpl.newSpellForItemPlacement(SpellKind.VAMPIRISM));
			return;
		case PALADIN:
			acc.add(foundry.getWeapon(WeaponKind.SWORD, true));
			acc.add(new ArmorImpl(ArmorKind.LEATHER, null, false));
			final Shield shield = new ShieldImpl(ShieldKind.MIDDLE_WOOD_SHIELD, null, false);
			acc.add(shield.addToRunicKindLevel(RunicKind.PARALYSIS, 3));
			return;
		case SLAYER: {
			Weapon w = foundry.getWeapon(WeaponKind.SWORD, true);
			for (SlayingKind sk : SlayingKind.values())
				w = w.addToRunicKindLevel(sk.toRunicKind(), 1);
			acc.add(w);
			acc.add(new RingImpl(RingKind.STRENGTH, 1, false));
			return;
		}
		case SOUTHERN_KNIGHT:
			acc.add(foundry.getWeapon(WeaponKind.FALCHION, true));
			// As in Inventories.getKnighInventory()
			acc.add(new ArmorImpl(ArmorKind.BANDED_MAIL, null, false));
			acc.add(new RingImpl(RingKind.TOUGHNESS, 1, false));
			return;
		case TOURIST:
			acc.add(foundry.getWeapon(WeaponKind.DAGGER, true));
			return;
		case VAMPIRE: {
			Weapon sword = foundry.getWeapon(WeaponKind.SWORD, true);
			sword = sword.addToRunicKindLevel(RunicKind.VAMPIRISM, 1);
			acc.add(sword);
			acc.add(SpellImpl.newSpellForItemPlacement(SpellKind.RAISE_SKELETON));
			return;
		}
		}
		throw Utils.newUnmatchedISE(this);
	}

	/** @return The class used if none has been specified. */
	public static Class getDefaultClass() {
		return Class.OPTIMIST;
	}
}
