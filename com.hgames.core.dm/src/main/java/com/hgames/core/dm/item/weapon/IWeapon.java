package com.hgames.core.dm.item.weapon;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.grid.Constants;
import com.hgames.core.dm.item.IRunic;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.IRunics;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.ItemWithRunics;
import com.hgames.lib.collection.multiset.EnumMultiset;

/**
 * @author smelC
 */
public interface IWeapon extends Item, ItemWithRunics {

	/**
	 * @return The parry value of this weapon. Does not include the vanilla
	 *         boost.
	 */
	public int getParry();

	/**
	 * For this method to return something > 0, {@link #getParry()} must be > 0.
	 * 
	 * @return The defense that this weapon provides, including the vanilla
	 *         runic. At least 0 (despite negative enchantments).
	 */
	public int getTotalDefense();

	/**
	 * Deprecated: use {@link #getMinDamage()} and {@link #getMaxDamage()}
	 * instead.
	 * 
	 * @return The damage that this weapon deals, runics excluded.
	 */
	@Deprecated
	public IWeaponDamage getDamage();

	public int getMinDamage();

	public int getMaxDamage();

	/**
	 * @param rk
	 * @return The runic of kind {@code rk} in {@code this} or {@code null} if
	 *         none.
	 */
	public/* @Nullable */IRunic getRunicOfKind(IRunic.RunicKind rk);

	@Override
	public IWeapon addToRunicKindLevel(/* @Nullable */ RunicKind rk, int variation);

	public IWeapon.WeaponKind getWeaponKind();

	public IWeapon deepClone();

	/**
	 * The various kinds of weapons.
	 * 
	 * @author smelC
	 */
	public static enum WeaponKind {
		AXE, DAGGER, FALCHION, GREAT_AXE, HAMMER, MONSTER_ONLY, WARHAMMER, SWORD;

		public ItemCategory getCategory() {
			switch (this) {
			case DAGGER:
			case SWORD:
			case FALCHION:
				return ItemCategory.LIGHT;
			case AXE:
			case HAMMER:
			case MONSTER_ONLY:
				return ItemCategory.MIDDLE;
			case GREAT_AXE:
			case WARHAMMER:
				return ItemCategory.HEAVY;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public int getRunicsLikeliness() {
			switch (this) {
			case AXE:
			case HAMMER:
				return 30;
			case DAGGER:
				return 80;
			case GREAT_AXE:
			case WARHAMMER:
				return 5;
			case MONSTER_ONLY:
				return 0;
			case SWORD:
			case FALCHION:
				return 50;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public int getSpecialLikeness() {
			switch (this) {
			case GREAT_AXE:
			case HAMMER:
			case WARHAMMER:
			case MONSTER_ONLY:
				return 0;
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
			case GREAT_AXE:
			case HAMMER:
			case MONSTER_ONLY:
			case WARHAMMER:
				return 0;
			case DAGGER:
				return 4;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public boolean isAxe() {
			switch (this) {
			case AXE:
			case GREAT_AXE:
				return true;
			case DAGGER:
			case FALCHION:
			case HAMMER:
			case MONSTER_ONLY:
			case SWORD:
			case WARHAMMER:
				return false;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public boolean isMetallic() {
			switch (this) {
			case AXE:
			case GREAT_AXE:
			case DAGGER:
			case FALCHION:
			case HAMMER:
			case SWORD:
			case WARHAMMER:
				return true;
			case MONSTER_ONLY:
				return false;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

	/**
	 * @author smelC
	 */
	public static enum WeaponActionKind {
		WIELD, UNEQUIP, DROP;
	}

	/**
	 * The base class of implementations of {@link IWeapon}.
	 * 
	 * @author smelC
	 */
	public static abstract class Skeleton extends Item.SkeletonWithRunics implements IWeapon {

		protected final IWeapon.WeaponKind wk;

		private static final long serialVersionUID = 6757923914514849832L;

		protected Skeleton(IWeapon.WeaponKind wk, /* @Nullable */ IRunics runics, boolean isCursed) {
			super(runics, isCursed);
			if (wk == null)
				throw new NullPointerException();
			this.wk = wk;
		}

		protected Skeleton(IWeapon.WeaponKind wk, boolean isCursed,
				/* @Nullable */ EnumMultiset<RunicKind> runics) {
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
			final IWeapon.Skeleton other = (IWeapon.Skeleton) obj;
			if (wk != other.wk)
				return false;
			return true;
		}

	}

	/**
	 * The basic implementation of {@link IWeapon}.
	 * 
	 * @author smelC
	 */
	public static class Impl extends Item.SkeletonWithRunics implements IWeapon {

		protected final WeaponKind wk;
		protected final int parry;
		protected final IWeaponDamage iwd;

		private static final long serialVersionUID = 6257000317314851659L;

		public Impl(IWeapon.WeaponKind wk, IWeaponDamage iwd, int parry, /* @Nullable */ IRunics runics,
				boolean isCursed) {
			super(runics, isCursed);
			this.wk = wk;
			assert iwd != null;
			this.iwd = iwd;
			this.parry = parry;
		}

		@SuppressWarnings("deprecation")
		@Override
		public IWeaponDamage getDamage() {
			return iwd;
		}

		@Override
		public int getMinDamage() {
			final int min = iwd.getMin();
			final int boost = getVanillaLevel();
			if (boost < 0)
				return Math.max(1, (min + boost));
			else
				return min + boost;
		}

		@Override
		public int getMaxDamage() {
			final int max = iwd.getMax();
			final int boost = getVanillaLevel();
			if (boost < 0)
				return Math.max(1, (max + boost));
			else
				return max + boost;
		}

		@Override
		public/* @Nullable */IRunic getRunicOfKind(IRunic.RunicKind rk) {
			return runics == null ? null : runics.getRunics().get(rk);
		}

		@Override
		public int getVanillaLevel() {
			final IRunic r = getRunicOfKind(RunicKind.VANILLA);
			return r == null ? 0 : r.getLevel();
		}

		@Override
		public int getParry() {
			return parry;
		}

		@Override
		public int getTotalDefense() {
			if (parry <= 0)
				return 0;
			else {
				return Math.max(0, parry + getVanillaLevel());
			}
		}

		@Override
		public boolean isMetallic() {
			return wk.isMetallic();
		}

		@Override
		public boolean shouldAutoPick() {
			return true;
		}

		@Override
		public IWeapon addToRunicKindLevel(RunicKind rk, int variation) {
			if (rk == null || variation == 0)
				return this;
			else {
				return new Impl(wk, iwd, parry,
						runics == null ? IRunics.Impl.of(rk, variation) : runics.addToKind(rk, variation),
						isCursed);
			}
		}

		@Override
		public ItemWithRunics curse() {
			return isCursed ? this : new Impl(wk, iwd, parry, runics, true);
		}

		@Override
		public char toDraw() {
			return Constants.WEAPON;
		}

		@Override
		public final ItemWithRunicKind getIWRKind() {
			return ItemWithRunicKind.WEAPON;
		}

		@Override
		public final IWeapon.WeaponKind getWeaponKind() {
			return wk;
		}

		@Override
		public IWeapon deepClone() {
			return new Impl(wk, iwd, parry, runics, isCursed);
		}

		@Override
		public int hashCode() {
			final int prime = 31;
			int result = super.hashCode();
			result = prime * result + ((iwd == null) ? 0 : iwd.hashCode());
			result = prime * result + parry;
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
			Impl other = (Impl) obj;
			if (iwd == null) {
				if (other.iwd != null)
					return false;
			} else if (!iwd.equals(other.iwd))
				return false;
			if (parry != other.parry)
				return false;
			if (wk != other.wk)
				return false;
			return true;
		}

		@Override
		public String toString() {
			final String parrys = parry == 0 ? "" : ("[" + parry + "]");
			return "(" + iwd + ")" + parrys + (runics == null ? "" : (" " + runics))
					+ (isCursed ? " (cursed)" : "");
		}
	}
}
