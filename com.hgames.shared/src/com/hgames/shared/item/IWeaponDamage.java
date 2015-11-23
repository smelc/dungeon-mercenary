package com.hgames.shared.item;

import java.io.Serializable;

import squidpony.squidmath.RNG;

/**
 * @author Clément Hurlin
 */
public interface IWeaponDamage extends Serializable {

	/**
	 * @param r
	 * @return The damages that this weapon dealt.
	 */
	public int deal(RNG r);

	/**
	 * @author Clément Hurlin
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
		public String toString() {
			String result = String.format("%dD%d", numbers, faces);
			if (0 < base)
				result = result + "+" + base;
			else if (base < 0)
				result = result + "-" + base;
			return result;
		}

	}
}
