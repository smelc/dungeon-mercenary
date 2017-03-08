package com.hgames.core.dm.player;

import java.util.List;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.IRunic.SlayingKind;
import com.hgames.core.dm.item.armor.Armor.ArmorKind;
import com.hgames.core.dm.item.armor.ArmorImpl;
import com.hgames.core.dm.item.ring.RingImpl;
import com.hgames.core.dm.item.ring.RingKind;
import com.hgames.core.dm.item.shield.Shield;
import com.hgames.core.dm.item.shield.Shield.ShieldKind;
import com.hgames.core.dm.item.spell.Spell.SpellKind;
import com.hgames.core.dm.item.spell.SpellImpl;
import com.hgames.core.dm.item.shield.ShieldImpl;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.weapon.Weapon;
import com.hgames.core.dm.item.weapon.Weapons;

public enum Class {
	ASSASSIN, BARBARIAN, CONJUROR_OF_CHEAP_TRICKS, OPTIMIST, ELEMENTS_CONJUROR, FILTH_ASSASSIN, FILTH_MAGE, KNIGHT, UNDEAD_COMMANDER, NECROMANCER, PALADIN, PRIEST, SLAYER, SOUTHERN_KNIGHT, TOURIST;

	private static final int FILTH_POISON_LEVEL = 4;

	/**
	 * Make {@code this} class contribute its objects to {@code acc}.
	 * 
	 * @param acc
	 */
	public void addItems(List<Item> acc) {
		switch (this) {
		case ASSASSIN: {
			Weapon w1 = Weapons.DAGGER.deepClone();
			w1 = w1.addToRunicKindLevel(RunicKind.QUIETUS, 1);
			acc.add(w1);
			Weapon w2 = Weapons.DAGGER.deepClone();
			w2 = w2.addToRunicKindLevel(RunicKind.PARALYSIS, 1);
			acc.add(w2);
			return;
		}
		case BARBARIAN:
			acc.add(Weapons.AXE.deepClone());
			return;
		case CONJUROR_OF_CHEAP_TRICKS:
			TOURIST.addItems(acc);
			acc.add(new SpellImpl(1, SpellKind.FORCE, false));
			acc.add(new SpellImpl(1, SpellKind.TELEPORTATION, false));
			acc.add(new RingImpl(RingKind.AWARENESS, 2, false));
			return;
		case OPTIMIST:
			acc.add(Weapons.DAGGER.deepClone());
			acc.add(new ArmorImpl(ArmorKind.LEATHER, null, false));
			return;
		case ELEMENTS_CONJUROR:
			TOURIST.addItems(acc);
			acc.add(new SpellImpl(1, SpellKind.FIREBOLT, false));
			acc.add(new SpellImpl(1, SpellKind.LIGHTNING, false));
			return;
		case FILTH_ASSASSIN: {
			Weapon w = Weapons.DAGGER.deepClone();
			w = w.addToRunicKindLevel(RunicKind.POISON, FILTH_POISON_LEVEL);
			acc.add(w);
			return;
		}
		case FILTH_MAGE:
			TOURIST.addItems(acc);
			/* Because spells start at +1 */
			acc.add(new SpellImpl(FILTH_POISON_LEVEL - 1, SpellKind.POISON, false));
			return;
		case KNIGHT:
			acc.add(Weapons.SWORD.deepClone());
			acc.add(new ArmorImpl(ArmorKind.BANDED_MAIL, null, false));
			return;
		case UNDEAD_COMMANDER:
			TOURIST.addItems(acc);
			acc.add(new SpellImpl(1, SpellKind.RAISE_SKELETON, false));
			acc.add(new SpellImpl(1, SpellKind.PROTECTION, false));
			return;
		case PRIEST:
			TOURIST.addItems(acc);
			acc.add(new SpellImpl(1, SpellKind.HEALTH, false));
			acc.add(new SpellImpl(1, SpellKind.PROTECTION, false));
			return;
		case NECROMANCER:
			TOURIST.addItems(acc);
			acc.add(new SpellImpl(1, SpellKind.RAISE_SKELETON, false));
			acc.add(new SpellImpl(1, SpellKind.VAMPIRISM, false));
			return;
		case PALADIN:
			acc.add(Weapons.SWORD.deepClone());
			acc.add(new ArmorImpl(ArmorKind.LEATHER, null, false));
			final Shield shield = new ShieldImpl(ShieldKind.LIGHT_WOOD_SHIELD, null, false);
			acc.add(shield.addToRunicKindLevel(RunicKind.PARALYSIS, 3));
			return;
		case SLAYER: {
			Weapon w = Weapons.SWORD.deepClone();
			for (SlayingKind sk : SlayingKind.values())
				w = w.addToRunicKindLevel(sk.toRunicKind(), 1);
			acc.add(w);
			acc.add(new RingImpl(RingKind.STRENGTH, 1, false));
			return;
		}
		case SOUTHERN_KNIGHT:
			acc.add(Weapons.FALCHION.deepClone());
			acc.add(new ArmorImpl(ArmorKind.BANDED_MAIL, null, false));
			return;
		case TOURIST:
			acc.add(Weapons.DAGGER.deepClone());
			return;
		}
		throw Utils.newUnmatchedISE(this);
	}

}
