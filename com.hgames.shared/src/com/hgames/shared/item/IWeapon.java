package com.hgames.shared.item;

import java.util.Iterator;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * @author Clément Hurlin
 */
public interface IWeapon extends Item {

	/**
	 * @return The number of runics on this weapon. Does not count the vanilla
	 *         runic.
	 */
	public int nbRunics();

	/**
	 * @return The parry value of this weapon.
	 */
	public int getParry();

	public IWeaponDamage getDamage();

	/**
	 * @param rk
	 * @return The runic of kind {@code rk} in {@code this} or {@code null} if
	 *         none.
	 */
	public @Nullable IRunic getRunicOfKind(IRunic.RunicKind rk);

	public IWeapon.WeaponKind getWeaponKind();

	public IWeapon clone();

	/**
	 * The various kinds of weapons.
	 * 
	 * @author Clément Hurlin
	 */
	public static enum WeaponKind {
		AXE, DAGGER, FALCHION, GREAT_AXE, HAMMER, MONSTER_ONLY, WARHAMMER, SWORD;

		public WeaponCategory getCategory() {
			switch (this) {
			case DAGGER:
			case SWORD:
			case FALCHION:
				return WeaponCategory.LIGHT;
			case AXE:
			case HAMMER:
			case MONSTER_ONLY:
				return WeaponCategory.MIDDLE;
			case GREAT_AXE:
			case WARHAMMER:
				return WeaponCategory.HEAVY;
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
	}

	public static enum WeaponCategory {
		LIGHT, MIDDLE, HEAVY
	}

	/**
	 * @author Clément Hurlin
	 */
	public static enum WeaponActionKind {
		WIELD, UNEQUIP, /* THROW, */ DROP;
	}

	/**
	 * The base class of implementations of {@link IWeapon}.
	 * 
	 * @author Clément Hurlin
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
		public final Item.Kind getItemKind() {
			return Item.Kind.WEAPON;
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
	 * @author Clément Hurlin
	 */
	public static class Impl extends IWeapon.Skeleton {

		protected final int parry;
		protected final IWeaponDamage iwd;

		protected final boolean canReceiveRunics;
		protected final @Nullable IRunics runics;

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
				@Nullable IRunics runics) {
			super(wk);
			this.iwd = iwd;
			this.parry = parry;
			this.canReceiveRunics = canReceiveRunics;
			this.runics = runics;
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

		@Override
		public IWeaponDamage getDamage() {
			return iwd;
		}

		@Override
		public @Nullable IRunic getRunicOfKind(IRunic.RunicKind rk) {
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
		public int getParry() {
			return parry;
		}

		@Override
		public <T> IColoredString<IColor> presentInInventory(HColorCenter<T> cc, IMessages msg,
				boolean expandRunics) {
			int vanilla = Integer.MIN_VALUE;

			if (runics != null) {
				for (IRunic r : runics.getRunics()) {
					if (r.getRunicKind() == IRunic.RunicKind.VANILLA) {
						vanilla = r.getLevel();
						break;
					}
				}
			}

			final IColoredString<IColor> result = new IColoredString.Impl<IColor>();
			result.append(toDraw(), cc.toIColor(cc.getColor(this)));
			result.append(" ", null);

			result.append(vanilla == Integer.MIN_VALUE || vanilla == 0
					? Utils.capitalizeFirst(msg.someWeaponKind(wk))
					: Utils.capitalizeFirst(msg.someWeaponKind(vanilla, wk)), null);

			if (runics != null) {
				final Iterator<IRunic> it = runics.getNonVanillaRunics().iterator();
				boolean first = true;
				while (it.hasNext()) {
					if (first) {
						result.append(" (", null);
						first = false;
					} else
						result.append(" ", null);
					final IRunic r = it.next();
					if (expandRunics)
						result.append(r.present(msg), null);
					else {
						final int level = r.getLevel();

						final IColor runicColor = r.getRunicKind().getColor();

						if (level < 0)
							result.append('-', runicColor);
						else if (0 < level)
							result.append('+', runicColor);

						if (level != 0)
							result.appendInt(Math.abs(level), runicColor);
					}
					if (!it.hasNext())
						result.append(")", null);
				}
			}

			return result;
		}

		@Override
		public IWeapon clone() {
			return new Impl(wk, iwd, parry, canReceiveRunics, runics);
		}

		@Override
		public String toString() {
			final String parrys = parry == 0 ? "" : ("[" + parry + "]");
			return String.format("(%s)%s%s", iwd, parrys, runics == null ? "" : (" " + runics));
		}
	}
}
