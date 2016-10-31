package com.hgames.shared.technique;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import com.hgames.shared.Utils;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Bresenham;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface IAOE {

	/**
	 * @return A freshly brewed mutable (if non-empty) collection.
	 */
	public Collection<CoordNDouble> effect();

	/**
	 * @author smelC
	 */
	public static class ExplosionAOE implements IAOE {

		private final Coord source;
		private final Direction direction;
		private final int strength;

		public ExplosionAOE(Coord source, Direction direction, int strength) {
			this.source = source;
			this.direction = direction;
			this.strength = strength;
		}

		@Override
		public List<CoordNDouble> effect() {
			if (strength == 0)
				return Collections.emptyList();
			else if (strength == 1) {
				final List<CoordNDouble> result = new ArrayList<CoordNDouble>(1);
				result.add(new CoordNDouble(source, 1.0));
				return result;
			} else {
				final List<CoordNDouble> result = new ArrayList<CoordNDouble>(4);
				result.add(new CoordNDouble(source, 1.0));
				if (direction != Direction.NONE) {
					/*
					 * Tetris-like piece for RIGHT, UP, LEFT, and DOWN; and
					 * otherwise a 2x2 square
					 */
					result.add(new CoordNDouble(source.translate(direction.counterClockwise()), 1.0));
					result.add(new CoordNDouble(source.translate(direction), 1.0));
					result.add(new CoordNDouble(source.translate(direction.clockwise()), 1.0));
				}
				return result;
			}
		}

	}

	/**
	 * @author smelC
	 */
	public static class BeamAOE implements IAOE {

		protected final Coord start;
		protected final Coord end;

		public BeamAOE(Coord start, Coord end) {
			this.start = start;
			this.end = end;
		}

		@Override
		public ArrayList<CoordNDouble> effect() {
			final Queue<Coord> line = Bresenham.line2D(start, end);
			final int nbc = line.size();
			final ArrayList<CoordNDouble> result = Utils.newArrayListWithCapacity(nbc);
			/* To go from 1.0 to 0.5 in the line */
			final float off = 0.5f / nbc;
			float now = 1.0f;
			for (Coord c : line) {
				result.add(new CoordNDouble(c, now));
				now -= off;
			}
			return result;
		}

	}

	/**
	 * @author smelC
	 */
	public static class BreathAOE implements IAOE {

		protected final Coord start;
		protected final Coord end;

		protected final Direction direction;

		/**
		 * @param start
		 *            The caster of the breath. It won't' be included in the
		 *            breath.
		 * @param end
		 *            The target
		 */
		public BreathAOE(Coord start, Coord end) {
			this.direction = Direction.toGoTo(start, end);
			this.start = start.translate(direction);
			this.end = end;
		}

		@Override
		public Set<CoordNDouble> effect() {
			final Set<CoordNDouble> result = new HashSet<CoordNDouble>();
			result.addAll(new BeamAOE(start, end).effect());
			result.addAll(new AroundAOE(end, direction).effect());
			return result;
		}

	}

	/**
	 * <pre>
	 *    X
	 * -> gX
	 *    X
	 * </pre>
	 * 
	 * <pre>
	 *    XX
	 *    gX
	 *  /
	 * </pre>
	 * 
	 * @author smelC
	 */
	public static class AroundAOE implements IAOE {

		public final Coord center;
		public final Direction dir;

		public AroundAOE(Coord center, Direction dir) {
			this.center = center;
			this.dir = dir;
		}

		@Override
		public Collection<CoordNDouble> effect() {
			final List<CoordNDouble> result = new ArrayList<>(3);
			result.add(new CoordNDouble(center.translate(dir.clockwise()), 1.0d));
			result.add(new CoordNDouble(center.translate(dir), 1.0d));
			result.add(new CoordNDouble(center.translate(dir.counterClockwise()), 1.0d));
			return result;
		}

	}

	/**
	 * @author smelC
	 */
	public static class CoordNDouble {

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

}
