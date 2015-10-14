package com.hgames.gdx;

import org.eclipse.jdt.annotation.Nullable;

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

	/**
	 * @param c
	 * @return {@code true} if this is a request to increase the font's size,
	 *         {@code false} if it is a request to decrease the font's size, and
	 *         {@code null} otherwise.
	 */
	public @Nullable Boolean isOffset(char c) {
		if (c == '-')
			return false;
		else if (c == '+')
			return true;
		else
			return null;
	}

	public boolean isInventory(char c) {
		return c == 'i';
	}

	public boolean isOmniscient(char c) {
		return c == 'o';
	}
}
