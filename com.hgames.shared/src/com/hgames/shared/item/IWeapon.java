package com.hgames.shared.item;

import java.awt.Color;

import org.eclipse.jdt.annotation.Nullable;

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

	public IWeapon clone();

	/**
	 * The base class of implementations of {@link IWeapon}.
	 * 
	 * @author Clément Hurlin
	 */
	public static abstract class Skeleton implements IWeapon {

		/* As in brogue */
		protected static final Color color = new Color(255, 255, 1);

		@Override
		public char toDraw() {
			return '→';
		}

		@Override
		public Color getColor() {
			return color;
		}

		@Override
		public final Kind getKind() {
			return Kind.WEAPON;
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
		 * @param iwd
		 * @param parry
		 */
		public Impl(IWeaponDamage iwd, int parry, boolean canReceiveRunics) {
			this(iwd, parry, canReceiveRunics, null);
		}

		/**
		 * A runics less weapon.
		 * 
		 * @param iwd
		 * @param parry
		 */
		public Impl(IWeaponDamage iwd, int parry, boolean canReceiveRunics, @Nullable IRunics runics) {
			this.iwd = iwd;
			this.parry = parry;
			this.canReceiveRunics = canReceiveRunics;
			this.runics = runics;
		}

		@Override
		public IWeapon addRunics(IRunics runics) {
			if (this.runics != null)
				throw new IllegalStateException("This weapon has runics already");
			return new Impl(iwd, parry, canReceiveRunics, runics);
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
		public IWeapon clone() {
			return new Impl(iwd, parry, canReceiveRunics, runics);
		}

		@Override
		public String toString() {
			final String parrys = parry == 0 ? "" : ("[" + parry + "]");
			return String.format("(%s)%s%s", iwd, parrys, runics == null ? "" : (" " + runics));
		}
	}
}
