package com.hgames.shared.item;

import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public interface IWeapon extends Item, ItemWithRunics {

	/**
	 * @return The number of runics on this weapon. Does not count the vanilla
	 *         runic.
	 */
	public int nbRunics();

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

	public IWeapon.WeaponKind getWeaponKind();

	public IWeapon clone();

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
	 * The base class of implementations of {@link IWeapon}.
	 * 
	 * @author smelC
	 */
	public static abstract class Skeleton extends Item.Skeleton implements IWeapon {

		protected final IWeapon.WeaponKind wk;

		private static final long serialVersionUID = 6757923914514849832L;

		protected Skeleton(IWeapon.WeaponKind wk) {
			if (wk == null)
				throw new NullPointerException();
			this.wk = wk;
		}

		@Override
		public char toDraw() {
			return '→';
		}

		@Override
		public final Item.ItemKind getItemKind() {
			return Item.ItemKind.WEAPON;
		}

		@Override
		public final IWeapon.WeaponKind getWeaponKind() {
			return wk;
		}

		@Override
		public abstract IWeapon clone();
	}

	/**
	 * The basic implementation of {@link IWeapon}.
	 * 
	 * @author smelC
	 */
	public static class Impl extends IWeapon.Skeleton {

		protected final int parry;
		protected final IWeaponDamage iwd;

		protected final boolean canReceiveRunics;
		protected final/* @Nullable */IRunics runics;

		private static final long serialVersionUID = 6257000317314851659L;

		/**
		 * A runics less weapon.
		 * 
		 * @param wk
		 * @param iwd
		 * @param parry
		 */
		public Impl(IWeapon.WeaponKind wk, IWeaponDamage iwd, int parry, boolean canReceiveRunics) {
			this(wk, iwd, parry, canReceiveRunics, null);
		}

		/**
		 * A runics less weapon.
		 * 
		 * @param wk
		 * @param iwd
		 * @param parry
		 */
		public Impl(IWeapon.WeaponKind wk, IWeaponDamage iwd, int parry, boolean canReceiveRunics,
				/* @Nullable */ IRunics runics) {
			super(wk);
			assert iwd != null;
			this.iwd = iwd;
			this.parry = parry;
			this.canReceiveRunics = canReceiveRunics;
			this.runics = runics;
		}

		@Override
		public/* @Nullable */IRunics getRunics() {
			return runics;
		}

		@Override
		public int nbRunics() {
			return runics == null ? 0 : Utils.size(runics.getNonVanillaRunics());
		}

		@Override
		public IWeapon addRunics(IRunics runics) {
			if (this.runics == null)
				return new Impl(wk, iwd, parry, canReceiveRunics, runics);
			else
				return new Impl(wk, iwd, parry, canReceiveRunics, this.runics.addRunics(runics));
		}

		@Override
		public boolean eligibleToReceiveRunics() {
			return canReceiveRunics;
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
			if (runics == null)
				return null;
			else {
				for (IRunic runic : runics.getRunics()) {
					if (rk.equals(runic.getRunicKind()))
						return runic;
				}
				return null;
			}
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
		public <T> IColoredString<IColor> presentInInventory(HColorCenter<T> cc, IMessages msg) {
			final IColoredString<IColor> result = new IColoredString.Impl<IColor>();
			result.append(toDraw(), cc.toIColor(cc.getColor(this)));
			result.append(" ", null);

			result.append(Utils.capitalizeFirst(
					msg.someWeaponKind(Item.Util.getLevel(this, RunicKind.VANILLA), wk)), null);

			presentNonVanillaRunics(msg, result, runics);

			return result;
		}

		@Override
		public boolean shouldAutoPick() {
			return true;
		}

		@Override
		public IWeapon clone() {
			return new Impl(wk, iwd, parry, canReceiveRunics, runics);
		}

		@Override
		public String toString() {
			final String parrys = parry == 0 ? "" : ("[" + parry + "]");
			return "(" + iwd + ")" + parrys + (runics == null ? "" : (" " + runics));
		}
	}
}
