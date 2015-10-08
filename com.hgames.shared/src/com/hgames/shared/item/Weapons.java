package com.hgames.shared.item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import squidpony.squidmath.RNG;

/**
 * Class containing instances of weapons. You should {@link IWeapon#clone()}
 * them when getting an instance.
 * 
 * @author Clément Hurlin
 */
public class Weapons {

	/*
	 * If you extend this list, do not forget to contribute to
	 * #ALL_WIELDABLE_WEAPONS
	 */
	public static final IWeapon AXE = new IWeapon.Impl(IWeapon.Kind.AXE, new IWeaponDamage.Dices(0, 4, 3), 0,
			true);
	public static final IWeapon FALCHION = new IWeapon.Impl(IWeapon.Kind.FALCHION, new IWeaponDamage.Dices(1,
			6, 1), 0, true);
	public static final IWeapon GREAT_AXE = new IWeapon.Impl(IWeapon.Kind.GREAT_AXE, new IWeaponDamage.Dices(
			0, 4, 4), 0, true);
	public static final IWeapon HAMMER = new IWeapon.Impl(IWeapon.Kind.HAMMER, new IWeaponDamage.Dices(0, 3,
			4), 0, true);
	public static final IWeapon LONG_SWORD = new IWeapon.Impl(IWeapon.Kind.LONG_SWORD,
			new IWeaponDamage.Dices(0, 6, 2), 1, true);
	public static final IWeapon SWORD = new IWeapon.Impl(IWeapon.Kind.SWORD,
			new IWeaponDamage.Dices(0, 6, 1), 1, true);

	/**
	 * Weapons that characters can wield.
	 */
	private static final List<IWeapon> ALL_WIELDABLE_WEAPONS;

	static {
		final List<IWeapon> b = new ArrayList<>(16);
		b.add(AXE);
		b.add(FALCHION);
		b.add(HAMMER);
		b.add(GREAT_AXE);
		b.add(LONG_SWORD);
		b.add(SWORD);
		ALL_WIELDABLE_WEAPONS = Collections.unmodifiableList(b);
	}

	/**
	 * @param rng
	 * @return A random member of {@link #ALL_WIELDABLE_WEAPONS}, appropriately
	 *         initialized.
	 */
	public static IWeapon getRandom(RNG rng) {
		return rng.getRandomElement(ALL_WIELDABLE_WEAPONS).clone();
	}

	/**
	 * @param iwd
	 * @return A runics less, parry less weapon.
	 */
	public static IWeapon newRunicsLessMonsterNoParryWeapon(IWeaponDamage iwd) {
		return new IWeapon.Impl(IWeapon.Kind.MONSTER_ONLY, iwd, 0, false, null);
	}
}
