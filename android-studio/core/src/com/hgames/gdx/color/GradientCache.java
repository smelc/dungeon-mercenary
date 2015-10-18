package com.hgames.gdx.color;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Queue;

import squidpony.squidmath.Bresenham;
import squidpony.squidmath.Coord3D;

import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IColorCenter;

/**
 * Do NOT put this type in squidlib, it's kinda dirty.
 * 
 * @author Clément Hurlin
 */
public class GradientCache<T extends IColor> {

	protected final IColorCenter<T> icc;

	protected final HashMap<GradientInput, ArrayList<T>> cache;

	/**
	 * A fresh cache.
	 * 
	 * @param icc
	 */
	public GradientCache(IColorCenter<T> icc) {
		this.icc = icc;

		this.cache = new HashMap<GradientInput, ArrayList<T>>();
	}

	/**
	 * @param from
	 * @param to
	 * @return The gradient from {@code from} to {@code to}. You should NOT
	 *         modify the returned list, otherwise you're corrupting the cache.
	 */
	public ArrayList<T> get(T from, T to) {
		GradientInput gi = new GradientInput(from, to);
		ArrayList<T> result = cache.get(gi);
		if (result != null)
			/* Cache hit */
			return result;

		final Queue<Coord3D> gradient = Bresenham.line3D(c3d(from), c3d(to));
		result = new ArrayList<>();
		for (Coord3D coord : gradient)
			result.add(icc.get(coord.x, coord.y, coord.z));

		/* Fill cache */
		cache.put(gi, result);

		return result;
	}

	private Coord3D c3d(IColor ic) {
		return new Coord3D(ic.getRed(), ic.getGreen(), ic.getBlue());
	}

	/**
	 * @author Clément Hurlin
	 */
	private final static class GradientInput {

		private final Object from;
		private final Object to;

		/**
		 * @param from
		 *            An object whose {@link #equals(Object)} and
		 *            {@link #hashCode()} compare values.
		 * @param to
		 *            An object of the same type as {@code from}.
		 */
		protected GradientInput(Object from, Object to) {
			this.from = from;
			this.to = to;
		}

		@Override
		public int hashCode() {
			return from.hashCode() + 31 * to.hashCode();
		}

		@Override
		public boolean equals(Object obj) {
			if (obj instanceof GradientInput) {
				final GradientInput ogi = (GradientInput) obj;
				return from.equals(ogi.from) && to.equals(ogi.to);
			} else
				return false;
		}

	}
}
