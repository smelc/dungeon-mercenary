package com.hgames.core.item.weapon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item.ItemCategory;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.IRNG;

/**
 * Class containing instances of weapons. You should {@link Weapon#deepClone()}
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
	public static final Weapon AXE = new WeaponImpl(Weapon.WeaponKind.AXE, new IWeaponDamage.Dices(6, 3, 1), -1, null,
			false);
	/** Damages: 3 + 1D4 = 2-5, parry: -3 */
	public static final Weapon BOW = new WeaponImpl(Weapon.WeaponKind.BOW, new IWeaponDamage.Dices(3, 4, 1), -3, null,
			false);
	/** Damages: 3 + 2D4 = 5-11, parry: -3 */
	public static final Weapon LONG_BOW = new WeaponImpl(Weapon.WeaponKind.BOW, new IWeaponDamage.Dices(3, 4, 2), -3,
			null, false);
	/** Damages: 28 + 1D10 = 29-38, parry: -5 */
	public static final Weapon CANON = new WeaponImpl(Weapon.WeaponKind.CROSSBOW, new IWeaponDamage.Dices(28, 10, 1),
			-5, null, false);
	/** Damages: 4 + 3D3 = 7-16, parry: -3 */
	public static final Weapon CROSSBOW = new WeaponImpl(Weapon.WeaponKind.CROSSBOW, new IWeaponDamage.Dices(4, 4, 3),
			-3, null, false);
	/** Damages: 2 + 1D2 = 3-4, parry: 0 */
	public static final Weapon DAGGER = new WeaponImpl(Weapon.WeaponKind.DAGGER, new IWeaponDamage.Dices(2, 2, 1), 0,
			null, false);
	/** Damages: 6 + 1D3 = 7-9, parry: -1 */
	public static final Weapon FALCHION = new WeaponImpl(Weapon.WeaponKind.FALCHION, new IWeaponDamage.Dices(1, 6, 1),
			0, null, false);
	/** Damages: 11 + 1D5 = 12-17, parry: -2 */
	public static final Weapon GREAT_AXE = new WeaponImpl(Weapon.WeaponKind.GREAT_AXE,
			new IWeaponDamage.Dices(11, 5, 1), -2, null, false);
	/** Damages: 12 + 1D8 = 13-20, parry: 0 */
	public static final Weapon HAMMER = new WeaponImpl(Weapon.WeaponKind.HAMMER, new IWeaponDamage.Dices(12, 8, 1), 0,
			null, false);
	/** Damages: 4 + 4D4 = 8-20, parry: -3 */
	public static final Weapon MUSKET = new WeaponImpl(Weapon.WeaponKind.MUSKET, new IWeaponDamage.Dices(4, 4, 4), -3,
			null, false);
	/** Damages: 14 + 1D10 = 15-24, parry: 0 */
	public static final Weapon WARHAMMER = new WeaponImpl(Weapon.WeaponKind.WARHAMMER,
			new IWeaponDamage.Dices(14, 10, 1), 0, null, false);
	/** Damages: 5 + 1D3 = 6-8, parry: 1 */
	public static final Weapon SWORD = new WeaponImpl(Weapon.WeaponKind.SWORD, new IWeaponDamage.Dices(6, 3, 1), 1,
			null, false);

	/**
	 * Weapons that characters can wield.
	 */
	public static final List<Weapon> ALL_PLAYER_WIELDABLE_WEAPONS;

	private static final List<Weapon> ALL_PLAYER_LIGHT_WEAPONS;
	private static final List<Weapon> ALL_PLAYER_MIDDLE_WEAPONS;
	private static final List<Weapon> ALL_PLAYER_HEAVY_WEAPONS;

	static {
		{
			final List<Weapon> b = new ArrayList<Weapon>(16);
			b.add(AXE);
			b.add(DAGGER);
			b.add(FALCHION);
			b.add(HAMMER);
			b.add(GREAT_AXE);
			b.add(WARHAMMER);
			b.add(SWORD);
			ALL_PLAYER_WIELDABLE_WEAPONS = Collections.unmodifiableList(b);
		}

		{
			final List<Weapon> l = new ArrayList<Weapon>(16);
			final List<Weapon> m = new ArrayList<Weapon>(16);
			final List<Weapon> h = new ArrayList<Weapon>(16);
			for (Weapon w : ALL_PLAYER_WIELDABLE_WEAPONS) {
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
			ALL_PLAYER_LIGHT_WEAPONS = Collections.unmodifiableList(l);
			ALL_PLAYER_MIDDLE_WEAPONS = Collections.unmodifiableList(m);
			ALL_PLAYER_HEAVY_WEAPONS = Collections.unmodifiableList(h);
		}
	}

	/**
	 * @param rng
	 * @return A random member of {@link #ALL_PLAYER_WIELDABLE_WEAPONS},
	 *         appropriately initialized.
	 */
	public static Weapon getRandom(IRNG rng) {
		return rng.getRandomElement(ALL_PLAYER_WIELDABLE_WEAPONS).deepClone();
	}

	/**
	 * @param rng
	 * @param c
	 * @return A random member whose category is {@code c}, correctly initialized.
	 */
	public static Weapon getRandomForPlayer(IRNG rng, ItemCategory c) {
		switch (c) {
		case HEAVY:
			return rng.getRandomElement(ALL_PLAYER_HEAVY_WEAPONS).deepClone();
		case LIGHT:
			return rng.getRandomElement(ALL_PLAYER_LIGHT_WEAPONS).deepClone();
		case MIDDLE:
			return rng.getRandomElement(ALL_PLAYER_MIDDLE_WEAPONS).deepClone();
		}
		throw Utils.newUnmatchedISE(c);
	}

	public static /* @Nullable */ Weapon getFreshClone(WeaponKind k) {
		switch (k) {
		case AXE:
			return AXE.deepClone();
		case BOW:
			return BOW.deepClone();
		case LONG_BOW:
			return LONG_BOW.deepClone();
		case CANON:
			return CANON.deepClone();
		case CROSSBOW:
			return CROSSBOW.deepClone();
		case DAGGER:
			return DAGGER.deepClone();
		case FALCHION:
			return FALCHION.deepClone();
		case GREAT_AXE:
			return GREAT_AXE.deepClone();
		case HAMMER:
			return HAMMER.deepClone();
		case MUSKET:
			return MUSKET.deepClone();
		case SWORD:
			return SWORD.deepClone();
		case WARHAMMER:
			return WARHAMMER.deepClone();
		case MONSTER_ONLY:
			Global.errLog(Tags.GAME, "Cannot obtain a " + k + " weapon");
			return null;
		}
		throw Utils.newUnmatchedISE(k);
	}

	/**
	 * @param iwd
	 * @return A runics less, parry less weapon.
	 */
	public static Weapon newRunicsLessMonsterNoParryWeapon(IWeaponDamage iwd, boolean isCursed) {
		return new WeaponImpl(Weapon.WeaponKind.MONSTER_ONLY, iwd, 0, null, isCursed);
	}

	/**
	 * @param iwd
	 * @param kind
	 *            The runic
	 * @param level
	 *            The runic's level
	 * @return A parry less weapon with one runic
	 */
	public static Weapon newSingleRunicMonsterNoParryWeapon(IWeaponDamage iwd, /* @Nullable */ RunicKind kind,
			int level, boolean isCursed) {
		final Weapon w = newRunicsLessMonsterNoParryWeapon(iwd, isCursed);
		return kind == null ? w : w.addToRunicKindLevel(kind, level);
	}

}
