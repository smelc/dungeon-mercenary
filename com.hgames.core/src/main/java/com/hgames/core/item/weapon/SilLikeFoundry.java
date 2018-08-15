package com.hgames.core.item.weapon;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.hgames.core.Utils;
import com.hgames.core.item.Item.ItemCategory;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class SilLikeFoundry implements Foundry {

	private final Map<WeaponKind, Weapon> kind2Weapon;

	/** Weapons that characters can wield. */
	private final List<WeaponKind> allPlayerWieldableWeapons;

	private final List<WeaponKind> allPlayersLightWeapons;
	private final List<WeaponKind> allPlayersMiddleWeapons;
	private final List<WeaponKind> allPlayersHeavyWeapons;

	public SilLikeFoundry() {
		this.kind2Weapon = new EnumMap<WeaponKind, Weapon>(WeaponKind.class);
		this.allPlayerWieldableWeapons = createPlayerWieldableWeapons();

		this.allPlayersLightWeapons = getPlayerWeaponsByCategory(this.allPlayerWieldableWeapons, ItemCategory.LIGHT);
		this.allPlayersMiddleWeapons = getPlayerWeaponsByCategory(this.allPlayerWieldableWeapons, ItemCategory.MIDDLE);
		this.allPlayersHeavyWeapons = getPlayerWeaponsByCategory(this.allPlayerWieldableWeapons, ItemCategory.HEAVY);

		for (WeaponKind wkind : WeaponKind.values()) {
			if (wkind != WeaponKind.MONSTER_ONLY)
				kind2Weapon.put(wkind, new WeaponImpl(wkind, getDamage(wkind), 0, null, false));
		}
	}

	/**
	 * @param rng
	 * @return A random member of {@link #ALL_PLAYER_WIELDABLE_WEAPONS},
	 *         appropriately initialized.
	 */
	@Override
	public Weapon getRandomForPlayer(IRNG rng) {
		return getWeapon(rng.getRandomElement(allPlayerWieldableWeapons), true);
	}

	/**
	 * @param rng
	 * @param c
	 * @return A random member whose category is {@code c}, correctly initialized.
	 */
	@Override
	public Weapon getRandomForPlayer(IRNG rng, ItemCategory c) {
		final boolean clone = true;
		switch (c) {
		case HEAVY:
			return getWeapon(rng.getRandomElement(allPlayersHeavyWeapons), clone);
		case LIGHT:
			return getWeapon(rng.getRandomElement(allPlayersLightWeapons), clone);
		case MIDDLE:
			return getWeapon(rng.getRandomElement(allPlayersMiddleWeapons), clone);
		}
		throw Utils.newUnmatchedISE(c);
	}

	@Override
	public Weapon getWeapon(WeaponKind wkind, boolean clone) {
		final Weapon weapon = kind2Weapon.get(wkind);
		return clone ? weapon.deepClone() : weapon;
	}

	private static List<WeaponKind> getPlayerWeaponsByCategory(List<WeaponKind> all, ItemCategory category) {
		final int sz = all.size();
		final List<WeaponKind> result = Lists.<WeaponKind>newArrayList();
		for (int i = 0; i < sz; i++) {
			final WeaponKind wkind = all.get(i);
			if (wkind.getCategory() == category)
				result.add(wkind);
		}
		return result;
	}

	private static List<WeaponKind> createPlayerWieldableWeapons() {
		final WeaponKind[] values = WeaponKind.values();
		final List<WeaponKind> result = Lists.newArrayListWithExpectedSize(values.length - 1);
		for (WeaponKind wkind : values) {
			if (wkind != WeaponKind.MONSTER_ONLY)
				result.add(wkind);
		}
		return Collections.unmodifiableList(result);
	}

	private static IWeaponDamage getDamage(WeaponKind kind) {
		/* Sil is mostly taken from Sil */

		int evasion = -128;
		int base = -128;
		int dices = -128;
		int faces = -128;

		switch (kind) {
		case AXE:
			base = 0;
			evasion = -3;
			dices = 3;
			faces = 4;
			break;
		case BOW:
			base = 0;
			evasion = -5;
			dices = 1;
			faces = 7;
			break;
		case CANON:
			base = 0;
			evasion = -12;
			dices = 4;
			faces = 6;
			break;
		case CROSSBOW:
			base = 0;
			evasion = -8;
			dices = 2;
			faces = 5;
			break;
		case DAGGER:
			base = 0;
			evasion = 0;
			dices = 1;
			faces = 5;
			break;
		case FALCHION:
			base = 0;
			evasion = -1;
			dices = 2;
			faces = 5;
			break;
		case GREAT_AXE:
			base = 0;
			evasion = -4;
			dices = 4;
			faces = 4;
			break;
		case HAMMER:
			/* Doesn't exist in Sil, took inspiration from WARHAMMER */
			base = 0;
			evasion = -2;
			dices = 2;
			faces = 3;
			break;
		case LONG_BOW:
			base = 0;
			evasion = -5;
			dices = 2;
			faces = 5;
			break;
		case MONSTER_ONLY:
			throw new IllegalStateException(kind + " should not receive a fixed damage");
		case MUSKET:
			base = 0;
			evasion = -5;
			dices = 2;
			faces = 6;
			break;
		case SWORD:
			/* Sil's long sword */
			base = 0;
			evasion = 1;
			dices = 2;
			faces = 5;
			break;
		case WARHAMMER:
			/* Sil values seemed too low, I've tuned them up */
			base = 0;
			evasion = -3;
			dices = 3;
			faces = 3;
			break;
		}

		if (evasion == -128 || base == -128 || dices == -128 || faces == -128)
			throw Exceptions.newUnmatchedISE(kind);

		return new IWeaponDamage.Dices(base, faces, dices);
	}

}
