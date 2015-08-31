package com.hgames.shared.messages;

/**
 * @author Clément Hurlin
 */
public interface IMessages {

	/**
	 * @return A message telling that the player can't go to this location.
	 */
	public String cannotGoGeneric();

	/**
	 * @return Messages telling the user bumped into a wall.
	 */
	public String[] bumpIntoWall();
}
