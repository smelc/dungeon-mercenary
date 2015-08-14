package com.hgames.shared.opensource.gridelement;

import squidpony.SColor;

import com.hgames.shared.opensource.grid.Constants;

/**
 * Constructors for instances of {@link IGridElement}.
 * 
 * @author Clément Hurlin
 */
public class GridElements {

	/**
	 * @param name
	 * @param c
	 * @param x
	 * @param y
	 * @param fgColor
	 * @return
	 */
	public static IGridElement createInanimate(String name, char c, int x, int y, SColor fgColor) {
		return new GridElement(name, c, false, x, y, false, false, Constants.INANIMATE_HEALTH, fgColor);
	}

	/**
	 * @param name
	 *            The player's name.
	 * @param x
	 *            The player's initial location.
	 * @param y
	 *            The player's initial location.
	 * @param health
	 * @param fgColor
	 *            The player's color.
	 * @return A player at (x,y) whose starting health is {@code health}.
	 */
	public static IGridElement createPlayer(String name, char sym, int x, int y, int health, SColor fgColor) {
		return new GridElement(name, sym, true, x, y, true, true, health, fgColor);
	}
}
