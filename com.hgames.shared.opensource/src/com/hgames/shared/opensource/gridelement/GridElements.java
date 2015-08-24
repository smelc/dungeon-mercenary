package com.hgames.shared.opensource.gridelement;

import squidpony.SColor;

import com.hgames.shared.opensource.team.ITeam;

/**
 * Constructors for instances of {@link IGridElement}.
 * 
 * @author Clément Hurlin
 */
public class GridElements {

	/**
	 * @param name
	 *            This element's name.
	 * @param c
	 *            This element symbol.
	 * @param x
	 *            This element's location, will never change.
	 * @param y
	 *            This element's location, will never change.
	 * @param fgColor
	 * @return An inanimate element at (x, y).
	 */
	public static IInanimateElement createInanimate(String name, char c, int x, int y, SColor fgColor) {
		return new IInanimateElement.Impl(name, c, x, y, fgColor);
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
	public static IAnimateElement createPlayer(String name, char sym, int x, int y, int health,
			SColor fgColor, ITeam team) {
		return new IAnimateElement.Impl(name, sym, x, y, health, fgColor, true, team);
	}
}
