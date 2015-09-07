package com.hgames.shared.item;

/**
 * @author Clément Hurlin
 */
public interface IWeapon extends Item {

	/**
	 * @return How this weapon deals damages.
	 */
	public IWeaponDamage getDamage();

	/**
	 * @return The parry value of this weapon.
	 */
	public int getParry();

	/**
	 * The basic implementation of {@link IWeapon}.
	 * 
	 * @author Clément Hurlin
	 */
	public static class Impl implements IWeapon {

		protected final int parry;

		protected final IWeaponDamage iwd;

		public Impl(IWeaponDamage iwd, int parry) {
			this.iwd = iwd;
			this.parry = parry;
		}

		@Override
		public IWeaponDamage getDamage() {
			return iwd;
		}

		@Override
		public int getParry() {
			return parry;
		}

	}
}
