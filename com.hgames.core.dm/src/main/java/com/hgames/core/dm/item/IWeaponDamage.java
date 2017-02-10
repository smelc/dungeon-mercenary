package com.hgames.core.dm.item;

import java.io.Serializable;

import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public interface IWeaponDamage extends Serializable {

	/**
	 * @param r
	 * @return The damages that this weapon dealt.
	 */
	public int deal(RNG r);

	/**
	 * @return The minimum that {@link #deal(RNG)} can return.
	 */
	public int getMin();

	/**
	 * @return The maximum that {@link #deal(RNG)} can return.
	 */
	public int getMax();

	/**
	 * @author smelC
	 */
	public static class Dices implements IWeaponDamage {

		protected final int base;

		/** Le nombre de faces des dés */
		protected final int faces;

		/** The number of dices */
		protected final int numbers;

		private static final long serialVersionUID = 1262775530174531519L;

		public Dices(int base, int faces, int numbers) {
			this.base = base;
			this.faces = faces;
			this.numbers = numbers;
		}

		@Override
		public int deal(RNG r) {
			int result = base;
			for (int i = 0; i < numbers; i++)
				result += r.nextInt(faces + 1);
			return result;
		}

		@Override
		public int getMin() {
			return base + numbers;
		}

		@Override
		public int getMax() {
			return base + (numbers * faces);
		}

		@Override
		public String toString() {
			String result = numbers + "D" + faces;
			if (0 < base)
				result += "+" + base;
			else if (base < 0)
				result += "-" + base;
			return result;
		}

	}
}
