package com.hgames.core.dm.item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.Item.ItemCategory;

import squidpony.squidmath.RNG;

/**
 * Class containing instances of weapons. You should {@link IWeapon#deepClone()}
 * them when getting an instance.
 * 
 * @author smelC
 */
public class Weapons {

	/*
	 * If you extend this list, do not forget to contribute to
	 * #ALL_WIELDABLE_WEAPONS
	 */
	/** Damages: 6 + 1D3 = 7-9, parry: -1 */
	public static final IWeapon AXE = new IWeapon.Impl(IWeapon.WeaponKind.AXE,
			new IWeaponDamage.Dices(6, 3, 1), -1, null, false);
	/** Damages: 2 + 1D2 = 3-4, parry: 0 */
	public static final IWeapon DAGGER = new IWeapon.Impl(IWeapon.WeaponKind.DAGGER,
			new IWeaponDamage.Dices(2, 2, 1), 0, null, false);
	/** Damages: 6 + 1D3 = 7-9, parry: -1 */
	public static final IWeapon FALCHION = new IWeapon.Impl(IWeapon.WeaponKind.FALCHION,
			new IWeaponDamage.Dices(1, 6, 1), 0, null, false);
	/** Damages: 11 + 1D5 = 12-17, parry: -2 */
	public static final IWeapon GREAT_AXE = new IWeapon.Impl(IWeapon.WeaponKind.GREAT_AXE,
			new IWeaponDamage.Dices(11, 5, 1), -2, null, false);
	/** Damages: 12 + 1D8 = 13-20, parry: 0 */
	public static final IWeapon HAMMER = new IWeapon.Impl(IWeapon.WeaponKind.HAMMER,
			new IWeaponDamage.Dices(12, 8, 1), 0, null, false);
	/** Damages: 14 + 1D10 = 15-24, parry: 0 */
	public static final IWeapon WARHAMMER = new IWeapon.Impl(IWeapon.WeaponKind.WARHAMMER,
			new IWeaponDamage.Dices(14, 10, 1), 0, null, false);
	/** Damages: 5 + 1D3 = 6-8, parry: 1 */
	public static final IWeapon SWORD = new IWeapon.Impl(IWeapon.WeaponKind.SWORD,
			new IWeaponDamage.Dices(6, 3, 1), 1, null, false);

	/**
	 * Weapons that characters can wield.
	 */
	public static final List<IWeapon> ALL_WIELDABLE_WEAPONS;

	private static final List<IWeapon> ALL_LIGHT_WEAPONS;
	private static final List<IWeapon> ALL_MIDDLE_WEAPONS;
	private static final List<IWeapon> ALL_HEAVY_WEAPONS;

	static {
		{
			final List<IWeapon> b = new ArrayList<>(16);
			b.add(AXE);
			b.add(DAGGER);
			b.add(FALCHION);
			b.add(HAMMER);
			b.add(GREAT_AXE);
			b.add(WARHAMMER);
			b.add(SWORD);
			ALL_WIELDABLE_WEAPONS = Collections.unmodifiableList(b);
		}

		{
			final List<IWeapon> l = new ArrayList<>(16);
			final List<IWeapon> m = new ArrayList<>(16);
			final List<IWeapon> h = new ArrayList<>(16);
			for (IWeapon w : ALL_WIELDABLE_WEAPONS) {
				switch (w.getWeaponKind().getCategory()) {
				case HEAVY:
					h.add(w);
					continue;
				case LIGHT:
					l.add(w);
					continue;
				case MIDDLE:
					m.add(w);
					continue;
				}
				throw Utils.newUnmatchedISE(w.getWeaponKind().getCategory());
			}
			ALL_LIGHT_WEAPONS = Collections.unmodifiableList(l);
			ALL_MIDDLE_WEAPONS = Collections.unmodifiableList(m);
			ALL_HEAVY_WEAPONS = Collections.unmodifiableList(h);
		}
	}

	/**
	 * @param rng
	 * @return A random member of {@link #ALL_WIELDABLE_WEAPONS}, appropriately
	 *         initialized.
	 */
	public static IWeapon getRandom(RNG rng) {
		return rng.getRandomElement(ALL_WIELDABLE_WEAPONS).deepClone();
	}

	/**
	 * @param rng
	 * @param c
	 * @return A random member whose category is {@code c}, correctly
	 *         initialized.
	 */
	public static IWeapon getRandom(RNG rng, ItemCategory c) {
		switch (c) {
		case HEAVY:
			return rng.getRandomElement(ALL_HEAVY_WEAPONS).deepClone();
		case LIGHT:
			return rng.getRandomElement(ALL_LIGHT_WEAPONS).deepClone();
		case MIDDLE:
			return rng.getRandomElement(ALL_MIDDLE_WEAPONS).deepClone();
		}
		throw Utils.newUnmatchedISE(c);
	}

	/**
	 * @param iwd
	 * @return A runics less, parry less weapon.
	 */
	public static IWeapon newRunicsLessMonsterNoParryWeapon(IWeaponDamage iwd, boolean isCursed) {
		return new IWeapon.Impl(IWeapon.WeaponKind.MONSTER_ONLY, iwd, 0, null, isCursed);
	}

	/**
	 * @param iwd
	 * @param kind
	 *            The runic
	 * @param level
	 *            The runic's level
	 * @return A parry less weapon with one runic
	 */
	public static IWeapon newSingleRunicMonsterNoParryWeapon(IWeaponDamage iwd,
			/* @Nullable */ RunicKind kind, int level, boolean isCursed) {
		final IWeapon w = newRunicsLessMonsterNoParryWeapon(iwd, isCursed);
		if (kind == null)
			return w;
		else
			return (IWeapon) w.addRunics(new IRunics.Impl(new IRunic.Impl(level, kind)));
	}

}
