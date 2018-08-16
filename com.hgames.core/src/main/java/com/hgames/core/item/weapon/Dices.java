package com.hgames.core.item.weapon;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class Dices implements IDamage {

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
	public int deal(IRNG r) {
		int result = base;
		for (int i = 0; i < numbers; i++)
			result += r.nextInt(faces + 1);
		return result;
	}

	@Override
	public void describe(StringBuilder builder) {
		builder.append(numbers);
		builder.append("D");
		builder.append(faces);
		if (base != 0) {
			builder.append(base < 0 ? "-" : "+");
			builder.append(Math.abs(base));
		}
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
	public IDamage multiply(int m) {
		/* example: 1D4+1 -> 2D4+2 */
		return new Dices(base * m, faces, numbers * m);
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + base;
		result = prime * result + faces;
		result = prime * result + numbers;
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Dices other = (Dices) obj;
		if (base != other.base)
			return false;
		if (faces != other.faces)
			return false;
		if (numbers != other.numbers)
			return false;
		return true;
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