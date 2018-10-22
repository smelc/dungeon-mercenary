package com.hgames.core;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

import com.hgames.rhogue.Tags;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class Coords {

	public static double distance(int x1, int y1, int x2, int y2) {
		return Math.sqrt((x1 - x2) * (x1 - x2) + (y1 - y2) * (y1 - y2));
	}

	public static boolean isAdjacent(Coord c1, Coord c2) {
		switch (Math.abs(c1.x - c2.x)) {
		case 0:
			return Math.abs(c1.y - c2.y) == 1;
		case 1:
			return c1.y == c2.y || Math.abs(c1.y - c2.y) == 1;
		default:
			return false;
		}
	}

	/** @return Whether {@code c} is adjacent to a member of {@code coords} */
	public static boolean isAdjacentToAny(Coord c, List<Coord> coords) {
		if (coords == null) return false;
		final int sz = coords.size();
		for (int i = 0; i < sz; i++)
			if(isAdjacent(c, coords.get(i))) return true;
		return false;
	}

	public static boolean anyContains(Iterable<? extends Collection<Coord>> collections, Coord c) {
		for (Collection<Coord> collection : collections) {
			if (collection.contains(c))
				return true;
		}
		return false;
	}

	public static boolean anyContainsAny(Iterable<? extends Collection<Coord>> collections,
			Collection<Coord> collection) {
		for (Collection<Coord> c : collections) {
			for (Coord d : collection) {
				if (c.contains(d))
					return true;
			}
		}
		return false;
	}

	public static Comparator<Coord> comparatorForDistanceFrom(final Coord c, final boolean orderAdjacents) {
		return new Comparator<Coord>() {
			@Override
			public int compare(Coord o1, Coord o2) {
				if (orderAdjacents && isAdjacent(o1, c) && isAdjacent(o2, c)) {
					final Direction card1 = c.toGoTo(o1);
					final Direction card2 = c.toGoTo(o2);
					return compareDirections(card1, card2);
				} else {
					final double d1 = o1.distance(c);
					final double d2 = o2.distance(c);
					return Double.compare(d1, d2);
				}
			}

			private int compareDirections(Direction card1, Direction card2) {
				if (card1.isCardinal()) {
					if (card2.isCardinal())
						return compareCardinals(card1, card2);
					else
						return -1;
				} else {
					if (card2.isCardinal())
						return 1;
					else
						return compareDiagonals(card1, card2);
				}
			}

			@SuppressWarnings("incomplete-switch")
			private int compareCardinals(Direction d1, Direction d2) {
				assert d1.isCardinal();
				assert d2.isCardinal();
				if (d1 == d2)
					return 0;
				if (d1 == null)
					/* Should not happen */
					return 1;
				else if (d2 == null)
					/* Should not happen */
					return -1;
				switch (d1) {
				case RIGHT:
					/* The most preferred one */
					return -1;
				case UP:
					return d2 == Direction.RIGHT ? 1 : -1;
				case LEFT:
					return d2 == Direction.DOWN ? -1 : 1;
				case DOWN:
					return 1;
				}
				Global.errLog(Tags.GENERATION, "Unexpected state in Coorsd::compareCardinals");
				return 0;
			}

			@SuppressWarnings("incomplete-switch")
			private int compareDiagonals(Direction d1, Direction d2) {
				assert d1.isDiagonal();
				assert d2.isDiagonal();
				if (d1 == d2)
					return 0;
				if (d1 == null)
					/* Should not happen */
					return 1;
				else if (d2 == null)
					/* Should not happen */
					return -1;
				switch (d1) {
				case DOWN_RIGHT:
					return -1;
				case UP_RIGHT:
					return d2 == Direction.DOWN_RIGHT ? 1 : -1;
				case UP_LEFT:
					return d2 == Direction.DOWN_LEFT ? -1 : 1;
				case DOWN_LEFT:
					return 1;
				}
				Global.errLog(Tags.GENERATION, "Unexpected state in Coorsd::compareCardinals");
				return 0;
			}
		};
	}
}
