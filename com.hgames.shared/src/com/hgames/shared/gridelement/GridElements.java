package com.hgames.shared.gridelement;

import com.hgames.shared.grid.ILevelColors;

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
	 *            The color of this element, in the list returned by
	 *            {@link ILevelColors#getWalls(ILevelColors.Layer)} for the
	 *            foreground layer.
	 * @return A wall at (x, y).
	 */
	public static IInanimateElement createWall(String name, char c, int x, int y, int fgColor) {
		return new IInanimateElement.Impl(name, c, x, y, true, fgColor);
	}

}
