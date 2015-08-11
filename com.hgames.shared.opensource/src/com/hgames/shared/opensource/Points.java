package com.hgames.shared.opensource;

import java.awt.Point;

/**
 * Pre-allocated, thread-safe, instances of {@link java.awt.Point}.
 * 
 * @author Clément Hurlin
 */
public class Points {

	private static final Point[][] POOL;

	private static final int POOL_BOUND = 256;

	static {
		POOL = new Point[POOL_BOUND][POOL_BOUND];
		for (int i = 0; i < POOL_BOUND; i++) {
			for (int j = 0; j < POOL_BOUND; j++)
				POOL[i][j] = new Point(i, j);
		}
	}

	/**
	 * @param x
	 * @param y
	 * @return A {@link Point} at coordinates {@code x} and {@code y}
	 */
	public static Point get(int x, int y) {
		if (0 <= x && x < POOL_BOUND && 0 <= y && y < POOL_BOUND)
			return POOL[x][y];
		else
			return new Point(x, y);
	}
}
