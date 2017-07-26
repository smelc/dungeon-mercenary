package com.hgames.core.animations;

import squidpony.squidmath.Coord;

/**
 * A pair of a {@link Coord} and a double.
 * 
 * @author smelC
 */
public class CoordNDouble {

	public final Coord c;
	public final double d;

	public CoordNDouble(Coord c, double d) {
		this.c = c;
		this.d = d;
	}

	public static boolean contains(Iterable<? extends CoordNDouble> cnds, Coord c) {
		for (CoordNDouble cnd : cnds) {
			if (cnd.c.equals(c))
				return true;
		}
		return false;
	}

	@Override
	public String toString() {
		return c + "[" + d + "]";
	}

}