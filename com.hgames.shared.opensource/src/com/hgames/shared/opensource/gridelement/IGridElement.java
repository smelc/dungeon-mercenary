package com.hgames.shared.opensource.gridelement;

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

	public boolean canMove();

	public boolean hasHealth();

	/**
	 * @return
	 * @throws IllegalStateException
	 *             If {@link #hasHealth()} does not hold.
	 */
	public int getHealth();

	/**
	 * @return The name of this element. It is the player's name if it is a
	 *         player, the monster's name otherwise.
	 */
	public String getName();

}
