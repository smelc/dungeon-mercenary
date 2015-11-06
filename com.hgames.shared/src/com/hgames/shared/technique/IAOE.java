package com.hgames.shared.technique;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.hgames.shared.Utils;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author Clément Hurlin
 */
public interface IAOE {

	public List<CoordNDouble> effect();

	/**
	 * @author Clément Hurlin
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
			} else { // if (2 <= strength && strength <= 4) {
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
				throw Utils.newUnmatchedISE(direction);
			}
		}

	}

	/**
	 * @author Clément Hurlin
	 */
	public static class CoordNDouble {

		public final Coord c;
		public final double d;

		public CoordNDouble(Coord c, double d) {
			this.c = c;
			this.d = d;
		}

	}

}
