package com.hgames.shared;

import squidpony.squidmath.Coord;

/**
 * @author Clément Hurlin
 */
public class Coords {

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

}
