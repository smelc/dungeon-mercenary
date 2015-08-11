package com.hgames.shared.opensource.gridelement;

/**
 * @author Clément Hurlin
 */
public class GridElements {

	/**
	 * @param name
	 * @param x
	 * @param y
	 * @param health
	 * @return A player at (x,y) whose starting health is {@code health}.
	 */
	public static IGridElement createNewPlayer(String name, int x, int y, int health) {
		return new GridElement(name, x, y, false, false, health);
	}

}
