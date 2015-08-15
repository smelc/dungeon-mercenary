package com.hgames.shared.opensource.gridelement;

import squidpony.SColor;

/**
 * Something that is on the grid.
 * 
 * @author churlin
 */
public interface IGridElement {

	/**
	 * @return The x-coordinate.
	 */
	public int getX();

	/**
	 * @return The ordinate.
	 */
	public int getY();

	/**
	 * Sets {@code this}' coordinates.
	 * 
	 * @param x
	 * @param y
	 */
	public void setXY(int x, int y);

	/**
	 * @return Whether this element is controlled by a player.
	 */
	public boolean isPlayer();

	public boolean canMove();

	public boolean hasHealth();

	/**
	 * @return
	 * @throws IllegalStateException
	 *             If {@link #hasHealth()} does not hold.
	 */
	public int getHealth();

	/**
	 * @return The symbol with which this element is drawn.
	 */
	public char getSymbol();

	/**
	 * @return The color of this element.
	 */
	public SColor getForegroundColor();

	/**
	 * @return The name of this element. It is the player's name if it is a
	 *         player, the monster's name otherwise.
	 */
	public String getName();

}
