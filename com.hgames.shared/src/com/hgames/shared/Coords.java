package com.hgames.shared;

import squidpony.squidmath.Coord;

/**
 * Pre-allocated instances of {@link Coord}. You should not mute them, as they
 * are shared.
 * 
 * @author Clément Hurlin
 */
public class Coords {

	/** The pool whose content is lazily allocated. */
	private static final Coord[][] POOL;

	private static final int POOL_BOUND = 256;

	static {
		POOL = new Coord[POOL_BOUND][POOL_BOUND];
	}

	/**
	 * @param x
	 * @param y
	 * @return A {@link Coord} at coordinates {@code x} and {@code y}
	 */
	/*
	 * If this method is used in a multithreaded environment, there are races on
	 * the content of {@link #POOL}. But they are benign, because all threads
	 * put equivalents value: we don't care which tread's value makes it. The
	 * only harm is that we may allocate more than once a Coord, but I prefer
	 * that over synchronizing this method.
	 */
	public static Coord get(int x, int y) {
		if (0 <= x && x < POOL_BOUND && 0 <= y && y < POOL_BOUND) {
			Coord c = POOL[x][y];
			if (c == null) {
				c = new Coord(x, y);
				POOL[x][y] = c;
			}
			assert c.x == x && c.y == y : "The cache of coordinates got corrupted";
			return c;
		} else
			return new Coord(x, y);
	}
}
