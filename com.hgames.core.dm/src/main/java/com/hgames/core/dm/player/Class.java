package com.hgames.core.dm.player;

import java.util.List;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.attack.ISpell;
import com.hgames.core.dm.attack.ISpell.SpellKind;
import com.hgames.core.dm.item.IArmor;
import com.hgames.core.dm.item.IWeapon;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.Shield;
import com.hgames.core.dm.item.Weapons;
import com.hgames.core.dm.item.IArmor.ArmorKind;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.IRunic.SlayingKind;
import com.hgames.core.dm.item.Shield.ShieldKind;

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
			IWeapon w1 = Weapons.DAGGER.deepClone();
			w1 = (IWeapon) w1.addToRunicKindLevel(RunicKind.QUIETUS, 1);
			acc.add(w1);
			IWeapon w2 = Weapons.DAGGER.deepClone();
			w2 = (IWeapon) w2.addToRunicKindLevel(RunicKind.PARALYSIS, 1);
			acc.add(w2);
			return;
		}
		case BARBARIAN:
			acc.add(Weapons.AXE.deepClone());
			return;
		case CONJUROR_OF_CHEAP_TRICKS:
			TOURIST.addItems(acc);
			acc.add(new ISpell.Impl(1, SpellKind.FORCE, false));
			acc.add(new ISpell.Impl(1, SpellKind.TELEPORTATION, false));
			return;
		case OPTIMIST:
			acc.add(Weapons.DAGGER.deepClone());
			acc.add(new IArmor.Impl(ArmorKind.LEATHER, null, false));
			return;
		case ELEMENTS_CONJUROR:
			TOURIST.addItems(acc);
			acc.add(new ISpell.Impl(1, SpellKind.FIREBOLT, false));
			acc.add(new ISpell.Impl(1, SpellKind.LIGHTNING, false));
			return;
		case FILTH_ASSASSIN: {
			IWeapon w = Weapons.DAGGER.deepClone();
			w = (IWeapon) w.addToRunicKindLevel(RunicKind.POISON, FILTH_POISON_LEVEL);
			acc.add(w);
			return;
		}
		case FILTH_MAGE:
			TOURIST.addItems(acc);
			/* Because spells start at +1 */
			acc.add(new ISpell.Impl(FILTH_POISON_LEVEL - 1, SpellKind.POISON, false));
			return;
		case KNIGHT:
			acc.add(Weapons.SWORD.deepClone());
			acc.add(new IArmor.Impl(ArmorKind.BANDED_MAIL, null, false));
			return;
		case UNDEAD_COMMANDER:
			TOURIST.addItems(acc);
			acc.add(new ISpell.Impl(1, SpellKind.RAISE_SKELETON, false));
			acc.add(new ISpell.Impl(1, SpellKind.PROTECTION, false));
			return;
		case PRIEST:
			TOURIST.addItems(acc);
			acc.add(new ISpell.Impl(1, SpellKind.HEALTH, false));
			acc.add(new ISpell.Impl(1, SpellKind.PROTECTION, false));
			return;
		case NECROMANCER:
			TOURIST.addItems(acc);
			acc.add(new ISpell.Impl(1, SpellKind.RAISE_SKELETON, false));
			acc.add(new ISpell.Impl(1, SpellKind.VAMPIRISM, false));
			return;
		case PALADIN:
			acc.add(Weapons.SWORD.deepClone());
			acc.add(new IArmor.Impl(ArmorKind.LEATHER, null, false));
			final Shield shield = new Shield.Impl(ShieldKind.LIGHT_WOOD_SHIELD, null, false);
			acc.add(shield.addToRunicKindLevel(RunicKind.PARALYSIS, 3));
			return;
		case SLAYER: {
			IWeapon w = Weapons.SWORD.deepClone();
			for (SlayingKind sk : SlayingKind.values())
				w = (IWeapon) w.addToRunicKindLevel(sk.toRunicKind(), 1);
			acc.add(w);
			return;
		}
		case SOUTHERN_KNIGHT:
			acc.add(Weapons.FALCHION.deepClone());
			acc.add(new IArmor.Impl(ArmorKind.BANDED_MAIL, null, false));
			return;
		case TOURIST:
			acc.add(Weapons.DAGGER.deepClone());
			return;
		}
		throw Utils.newUnmatchedISE(this);
	}

}
