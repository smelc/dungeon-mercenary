package com.hgames.shared.item;

import java.util.Iterator;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Utils;
import com.hgames.shared.messages.IMessages;

/**
 * @author Clément Hurlin
 */
public interface IWeapon extends Item {

	public boolean canReceiveRunics();

	/**
	 * @return How this weapon deals damages.
	 * @throws IllegalStateException
	 *             If this weapon cannot receive runics (i.e. if
	 *             {@link #canReceiveRunics()} doesn't hold.
	 */
	public IWeapon addRunics(IRunics runics);

	/**
	 * @return The parry value of this weapon.
	 */
	public int getParry();

	public IWeaponDamage getDamage();

	public IWeapon.Kind getWeaponKind();

	public IWeapon clone();

	/**
	 * The various kinds of weapons.
	 * 
	 * @author Clément Hurlin
	 */
	public static enum Kind {
		AXE, FALCHION, GREAT_AXE, HAMMER, MONSTER_ONLY, LONG_SWORD, SWORD;
	}

	/**
	 * The base class of implementations of {@link IWeapon}.
	 * 
	 * @author Clément Hurlin
	 */
	public static abstract class Skeleton extends Item.Skeleton implements IWeapon {

		protected final IWeapon.Kind wk;

		protected Skeleton(IWeapon.Kind wk) {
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
		public final IWeapon.Kind getWeaponKind() {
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

		/**
		 * A runics less weapon.
		 * 
		 * @param wk
		 * @param iwd
		 * @param parry
		 */
		public Impl(IWeapon.Kind wk, IWeaponDamage iwd, int parry, boolean canReceiveRunics) {
			this(wk, iwd, parry, canReceiveRunics, null);
		}

		/**
		 * A runics less weapon.
		 * 
		 * @param wk
		 * @param iwd
		 * @param parry
		 */
		public Impl(IWeapon.Kind wk, IWeaponDamage iwd, int parry, boolean canReceiveRunics,
				@Nullable IRunics runics) {
			super(wk);
			this.iwd = iwd;
			this.parry = parry;
			this.canReceiveRunics = canReceiveRunics;
			this.runics = runics;
		}

		@Override
		public IWeapon addRunics(IRunics runics) {
			if (this.runics != null)
				throw new IllegalStateException("This weapon has runics already");
			return new Impl(wk, iwd, parry, canReceiveRunics, runics);
		}

		@Override
		public boolean canReceiveRunics() {
			return canReceiveRunics;
		}

		@Override
		public IWeaponDamage getDamage() {
			return iwd;
		}

		@Override
		public int getParry() {
			return parry;
		}

		@Override
		public String present(IMessages msg, boolean expandRunics) {
			int vanilla = Integer.MIN_VALUE;

			if (runics != null) {
				for (IRunic r : runics.getRunics()) {
					if (r.getKind() == IRunic.Kind.VANILLA) {
						vanilla = r.getLevel();
						break;
					}
				}
			}

			final String presentedKind = msg.present(wk);

			final StringBuilder result = new StringBuilder(32);
			if (vanilla == Integer.MIN_VALUE || vanilla == 0)
				result.append(Utils.capitalizeFirst(presentedKind));
			else {
				if (0 < vanilla)
					result.append('+');
				result.append(vanilla);
				result.append(" ");
				result.append(presentedKind);
			}

			if (runics != null) {
				final Iterator<IRunic> it = runics.getNonVanillaRunics().iterator();
				while (it.hasNext()) {
					result.append(" ");
					final IRunic r = it.next();
					if (expandRunics)
						result.append(r.present(msg));
					else {
						final int level = r.getLevel();

						if (level < 0)
							result.append('-');
						else if (0 < level)
							result.append('+');

						if (level != 0)
							result.append(Math.abs(level));
					}
				}
			}

			return result.toString();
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
