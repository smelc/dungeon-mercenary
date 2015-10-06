package com.hgames.gdx;

import squidpony.squidgrid.Direction;

import com.hgames.shared.KeysInterpretation;

/**
 * @author Clément Hurlin
 */
/* FIXME CH Implement IKeysInterpretation ? */
public class GDXKeysInterpretation extends KeysInterpretation {

	public GDXKeysInterpretation() {
		/* Nothing to do */
	}

	/**
	 * @param c
	 *            A key typed.
	 * @return The direction corresponding to {@code c}, if any.
	 */
	public Direction getDirection(char c) {
		switch (c) {
		case 'j':
			return Direction.DOWN;
		case 'k':
			return Direction.UP;
		case 'h':
			return Direction.LEFT;
		case 'l':
			return Direction.RIGHT;
		case 'b':
			return Direction.DOWN_LEFT;
		case 'n':
			return Direction.DOWN_RIGHT;
		case 'u':
			return Direction.UP_RIGHT;
		case 'y':
			return Direction.UP_LEFT;
		default:
			return null;
		}
	}
}
