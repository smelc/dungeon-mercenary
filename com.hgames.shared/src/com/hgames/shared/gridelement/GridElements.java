package com.hgames.shared.gridelement;

import java.awt.Color;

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
	 * @return A wall at (x, y).
	 */
	public static IInanimateElement createWall(String name, char c, int x, int y, Color fgColor) {
		return new IInanimateElement.Impl(name, c, x, y, fgColor, true);
	}

}
