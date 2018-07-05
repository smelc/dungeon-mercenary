package com.hgames.core.animations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.hgames.lib.collection.list.Lists;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Bresenham;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class AOEs {

	private static final float INIT = 1.0f;
	private static final float MEDIUM = 0.5f;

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
	 */
	public static ArrayList<CoordNDouble> around(Coord center, Direction dir) {
		final ArrayList<CoordNDouble> result = new ArrayList<>(3);
		result.add(new CoordNDouble(center.translate(dir.clockwise()), 1.0d));
		result.add(new CoordNDouble(center.translate(dir), 1.0d));
		result.add(new CoordNDouble(center.translate(dir.counterClockwise()), 1.0d));
		return result;
	}

	public static List<CoordNDouble> at(Coord where) {
		return Lists.newSingletonArrayList(new CoordNDouble(where, 1.0d));
	}

	public static ArrayList<CoordNDouble> beam(Coord[] line) {
		final int nbc = line.length;
		final ArrayList<CoordNDouble> result = new ArrayList<CoordNDouble>(nbc);
		/* To go from INIT to MEDIUM in the line */
		final float off = MEDIUM / nbc;
		float now = INIT;
		for (Coord c : line) {
			result.add(new CoordNDouble(c, now));
			now -= off;
		}
		return result;
	}

	public static Set<CoordNDouble> breath(Coord start, Coord end) {
		final Direction direction = Direction.toGoTo(start, end);
		final Set<CoordNDouble> result = new HashSet<CoordNDouble>();
		result.addAll(AOEs.beam(Bresenham.line2D_(start.translate(direction), end)));
		result.addAll(AOEs.around(end, direction));
		return result;
	}

	public static List<CoordNDouble> nine(Coord center) {
		final List<CoordNDouble> result = new ArrayList<CoordNDouble>(9);
		final float f = 1.0f;
		for (Direction d : Direction.values()) {
			if (d != Direction.NONE)
				result.add(new CoordNDouble(center.translate(d), f));
		}
		return result;
	}

	public static List<CoordNDouble> explosion(Coord source, Direction direction, int strength) {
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
				 * Tetris-like piece for RIGHT, UP, LEFT, and DOWN; and otherwise a 2x2 square
				 */
				result.add(new CoordNDouble(source.translate(direction.counterClockwise()), 1.0));
				result.add(new CoordNDouble(source.translate(direction), 1.0));
				result.add(new CoordNDouble(source.translate(direction.clockwise()), 1.0));
			}
			return result;
		}
	}

	public static ArrayList<CoordNDouble> path(List<Coord> line) {
		final int nbc = line.size();
		final ArrayList<CoordNDouble> result = new ArrayList<CoordNDouble>(nbc);
		/* To go from INIT to MEDIUM in the line */
		final float off = MEDIUM / nbc;
		float now = INIT;
		for (int i = 0; i < nbc; i++) {
			final Coord c = line.get(i);
			result.add(new CoordNDouble(c, now));
			now -= off;
		}
		return result;
	}

}