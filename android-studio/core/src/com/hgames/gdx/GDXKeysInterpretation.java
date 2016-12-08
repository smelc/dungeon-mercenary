package com.hgames.gdx;

import com.hgames.shared.KeysInterpretation;

import squidpony.squidgrid.Direction;

/**
 * @author smelC
 */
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
		case 'J':
			return Direction.DOWN;
		case 'k':
		case 'K':
			return Direction.UP;
		case 'h':
		case 'H':
			return Direction.LEFT;
		case 'l':
		case 'L':
			return Direction.RIGHT;
		case 'b':
		case 'B':
			return Direction.DOWN_LEFT;
		case 'n':
		case 'N':
			return Direction.DOWN_RIGHT;
		case 'u':
		case 'U':
			return Direction.UP_RIGHT;
		case 'y':
		case 'Y':
			return Direction.UP_LEFT;
		default:
			return null;
		}
	}

	/**
	 * @param c
	 * @return {@code true} if this is a request to increase the font's size,
	 *         {@code false} if it is a request to decrease the font's size, and
	 *         {@code null} otherwise.
	 */
	public/* @Nullable */Boolean isOffset(char c) {
		if (c == '-')
			return false;
		else if (c == '+')
			return true;
		else
			return null;
	}

	public boolean isEscape(char c) {
		return c == '';
	}

	public boolean isBackSpace(char c) {
		return c == '';
	}

	public boolean isHelp(char c) {
		return c == '?';
	}
}
