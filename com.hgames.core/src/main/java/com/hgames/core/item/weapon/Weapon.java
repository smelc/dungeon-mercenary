package com.hgames.core.item.weapon;

import com.hgames.core.Utils;
import com.hgames.core.grid.Constants;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.multiset.EnumMultiset;

/**
 * @author smelC
 */
public interface Weapon extends Item, ItemWithRunics {

	/**
	 * @return The parry value of this weapon. Does not include the vanilla boost.
	 *         In the new Sil-like system, it is the weapon's evasion. It can be
	 *         negative.
	 */
	// FIXME Convert to short
	public int getParry();

	/**
	 * For this method to return something > 0, {@link #getParry()} must be > 0.
	 * 
	 * @return The defense that this weapon provides, including the vanilla runic.
	 *         At least 0 (despite negative enchantments).
	 */
	public int getTotalDefense();

	/**
	 * Please do not add callers to this method. Prefer using
	 * {@link #getMinDamage(int)} and {@link #getMaxDamage(int)} instead, to avoid
	 * depending on {@link IDamage} and to have the vanilla boost dealt with
	 * internally.
	 * 
	 * @return The damage that this weapon deals, runics excluded.
	 */
	public IDamage getDamage();

	/**
	 * @param strength
	 *            The bonus given by rings of strength (if any)
	 */
	public int getMinDamage(int strength);

	/**
	 * @return The minimum damage per turn that this weapon deals.
	 */
	@Deprecated
	public float getMinDPT(int strength);

	/**
	 * @param strength
	 *            The bonus given by rings of strength (if any)
	 */
	public int getMaxDamage(int strength);

	/**
	 * @return The minimum damage per turn that this weapon deals.
	 */
	@Deprecated
	public float getMaxDPT(int strength);

	/** @return The number of turns to hit. */
	public int nbTurnsPerHit();

	/**
	 * @param rk
	 * @return The runic of kind {@code rk} in {@code this} or {@code null} if none.
	 */
	public/* @Nullable */IRunic getRunicOfKind(IRunic.RunicKind rk);

	@Override
	public Weapon addToRunicKindLevel(/* @Nullable */ RunicKind rk, int variation);

	public Weapon.WeaponKind getWeaponKind();

	@Override
	public Weapon deepClone();

	/**
	 * The various kinds of weapons.
	 * 
	 * @author smelC
	 */
	// FIXME CH Add BARE_HANDS
	public static enum WeaponKind {
		// Don't rename members, they are used in i18n
		/** A one handed axe */
		BATTLE_AXE,
		/** Bows */
		BOW, LONG_BOW,
		CANON, CROSSBOW, DAGGER, FALCHION,
		/** A two-handed axe */
		GREAT_AXE,
		/** A one-handed hammer */
		BATTLE_HAMMER,
		/** Can hit one cell far away */
		SPEAR,
		/** The weapon of most monsters */
		MONSTER_ONLY,
		/** A ranged black powder weapon */
		MUSKET,
		/** A two-handed hammer */
		WARHAMMER,
		// FIXME Rename me into LONGSWORD
		SWORD;

		public boolean canBurn() {
			switch (this) {
			case BOW:
			case SPEAR:
			case LONG_BOW:
				return true;
			case BATTLE_AXE:
			case CANON:
			case CROSSBOW:
			case DAGGER:
			case FALCHION:
			case GREAT_AXE:
			case BATTLE_HAMMER:
			case MONSTER_ONLY:
			case MUSKET:
			case SWORD:
			case WARHAMMER:
				return false;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		public int critical() {
			switch (this) {
			case DAGGER: return 1;
				//$CASES-OMITTED$
			default: return 0;
			}
		}

		public ItemCategory getItemCategory() {
			switch (this) {
			case BOW:
			case CROSSBOW:
			case DAGGER:
			case SPEAR:
			case SWORD:
			case FALCHION:
				return ItemCategory.LIGHT;
			case BATTLE_AXE:
			case LONG_BOW:
			case BATTLE_HAMMER:
			case MONSTER_ONLY:
			case MUSKET:
				return ItemCategory.MIDDLE;
			case CANON:
			case GREAT_AXE:
			case WARHAMMER:
				return ItemCategory.HEAVY;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public int getRunicsLikeliness() {
			switch (this) {
			case BATTLE_AXE:
			case BOW:
			case LONG_BOW:
			case CROSSBOW:
			case BATTLE_HAMMER:
			case MUSKET:
				return 30;
			case DAGGER:
				return 80;
			case GREAT_AXE:
			case WARHAMMER:
				return 5;
			case CANON:
			case MONSTER_ONLY:
				return 0;
			case FALCHION:
			case SPEAR:
			case SWORD:
				return 50;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public boolean hasSpecialAttack() {
			return toSpecialAttackKind() != null;
		}

		public boolean isMetallic() {
			switch (this) {
			case BATTLE_AXE:
			case CANON:
			case GREAT_AXE:
			case DAGGER:
			case FALCHION:
			case BATTLE_HAMMER:
			case MUSKET:
			case SWORD:
			case WARHAMMER:
				return true;
			case BOW:
			case SPEAR:
			case LONG_BOW:
			case CROSSBOW:
			case MONSTER_ONLY:
				return false;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		/** @return Whether this weapon attacks from a distance */
		public boolean isRangedWeapon() {
			return toRangedWeaponKind() != null;
		}

		public boolean isTwoHanded() {
			switch (this) {
			case BOW:
			case SPEAR:
			case LONG_BOW:
			case CANON:
			case CROSSBOW:
			case MUSKET:
			case GREAT_AXE:
			case WARHAMMER:
				return true;
			case BATTLE_AXE:
			case DAGGER:
			case FALCHION:
			case BATTLE_HAMMER:
			case MONSTER_ONLY:
			case SWORD:
				return false;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		@Deprecated
		public boolean shouldBeDescribedOnMonsters() {
			switch (this) {
			case MONSTER_ONLY:
				return false;
			case BATTLE_AXE:
			case BOW:
			case SPEAR:
			case LONG_BOW:
			case CANON:
			case CROSSBOW:
			case DAGGER:
			case FALCHION:
			case GREAT_AXE:
			case BATTLE_HAMMER:
			case MUSKET:
			case SWORD:
			case WARHAMMER:
				return true;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		/** @return The corresponding {@link RangedWeaponKind} or null */
		public /* @Nullable */ RangedWeaponKind toRangedWeaponKind() {
			switch (this) {
			case BOW:      return RangedWeaponKind.BOW;
			case LONG_BOW: return RangedWeaponKind.LONG_BOW;
			case CANON:    return RangedWeaponKind.CANON;
			case CROSSBOW: return RangedWeaponKind.CROSSBOW;
			case MUSKET:   return RangedWeaponKind.MUSKET;
			case BATTLE_AXE: case BATTLE_HAMMER: case DAGGER: case FALCHION: case GREAT_AXE:
			case SPEAR: case MONSTER_ONLY: case SWORD: case WARHAMMER:
				return null;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		/** @return The corresponding {@link SpecialAttackKind} or null */
		public /* @Nullable */ SpecialAttackKind toSpecialAttackKind() {
			switch (this) {
			case BATTLE_AXE: return SpecialAttackKind.AXE;
			case DAGGER:     return SpecialAttackKind.DAGGER;
			case FALCHION:   return SpecialAttackKind.FALCHION;
			case SWORD:      return SpecialAttackKind.SWORD;
			case BATTLE_HAMMER: case BOW: case LONG_BOW: case CANON: case CROSSBOW: case GREAT_AXE:
			case SPEAR: case MONSTER_ONLY: case MUSKET: case WARHAMMER:
				return null;
			}
			throw Exceptions.newUnmatchedISE(this);
		}
	}

	/**
	 * The subset of {@link WeaponKind} with a special attack.
	 * 
	 * @author smelC
	 */
	public static enum SpecialAttackKind {
		DAGGER, AXE, FALCHION, SWORD;

		public int getSpecialLikeness() {
			switch (this) {
			case DAGGER:
				return 20;
			case AXE:
			case FALCHION:
				return 50;
			case SWORD:
				return 100;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public int getSpecialIncreasePerVanillaLevel() {
			switch (this) {
			case AXE:
				return 5;
			case FALCHION:
				return 10;
			case SWORD:
				return 0;
			case DAGGER:
				return 4;
			}
			throw Exceptions.newUnmatchedISE(this);
		}
	}

	/**
	 * The kind of ranged weapons.
	 * 
	 * @author smelC
	 */
	public static enum RangedWeaponKind {
		BOW, LONG_BOW, CANON, CROSSBOW, MUSKET;

		public int getAimTime() {
			switch (this) {
			case BOW:
			case LONG_BOW:
			case MUSKET:
				return 0;
			case CANON:
				return 3;
			case CROSSBOW:
				return 1;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		/**
		 * @return The factor by which to multiply the duration of the shoot animation.
		 *         > 1 for slow projectiles, < 1 for fast projectiles.
		 */
		public float getDurationMultiplier() {
			switch (this) {
			case BOW:
			case LONG_BOW:
				return 1.5f;
			case CROSSBOW:
				return 1f;
			case CANON:
			case MUSKET:
				return 0.75f;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		/** @return The maximum firing distance */
		public int getMaxDistance() {
			switch (this) {
			case BOW:
				return 6;
			case CROSSBOW:
				return 8;
			case CANON:
			case LONG_BOW:
				return 10;
			case MUSKET:
				return 5;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		public char getProjectileSymbol() {
			switch (this) {
			case BOW:
			case LONG_BOW:
			case CROSSBOW:
				return Constants.WEAPON;
			case CANON:
				return Constants.SHIELD;
			case MUSKET:
				return ';';
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		public int getReloadTime() {
			switch (this) {
			case BOW:
			case LONG_BOW:
				return 0;
			case CANON:
				return 5;
			case CROSSBOW:
				return 3;
			case MUSKET:
				return 2;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		/** @return The number of adjacent cells to black tint when shooting */
		public int getShootTints() {
			switch (this) {
			case BOW:
			case LONG_BOW:
			case CROSSBOW:
				return 0;
			case CANON:
				return 8;
			case MUSKET:
				return 5;
			}
			throw Exceptions.newUnmatchedISE(this);
		}
	}

	/**
	 * @author smelC
	 */
	public static enum WeaponActionKind {
		WIELD, UNEQUIP, DROP;
	}

	/**
	 * The base class of implementations of {@link Weapon}.
	 * 
	 * @author smelC
	 */
	public static abstract class Skeleton extends Item.SkeletonWithRunics implements Weapon {

		protected final Weapon.WeaponKind wk;

		private static final long serialVersionUID = 6757923914514849832L;

		protected Skeleton(Weapon.WeaponKind wk, /* @Nullable */ IRunics runics, boolean isCursed) {
			super(runics, isCursed);
			if (wk == null)
				throw new NullPointerException();
			this.wk = wk;
		}

		protected Skeleton(Weapon.WeaponKind wk, boolean isCursed, /* @Nullable */ EnumMultiset<RunicKind> runics) {
			super(runics, isCursed);
			if (wk == null)
				throw new NullPointerException();
			this.wk = wk;
		}

		@Override
		public int hashCode() {
			final int prime = 31;
			int result = super.hashCode();
			result = prime * result + ((wk == null) ? 0 : wk.hashCode());
			return result;
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (!super.equals(obj))
				return false;
			if (getClass() != obj.getClass())
				return false;
			final Weapon.Skeleton other = (Weapon.Skeleton) obj;
			if (wk != other.wk)
				return false;
			return true;
		}

	}
}
