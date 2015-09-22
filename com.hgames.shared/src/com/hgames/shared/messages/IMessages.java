package com.hgames.shared.messages;

/**
 * Text displayed to the user. Each implementation gives messages in a specific
 * language.
 * 
 * @author Clément Hurlin
 * 
 * @see EnglishMessages
 */
public interface IMessages {

	public String getGoblin();

	public String getGoblinLeader();

	public String getKobold();

	public String getGiantRat();

	public String getRat();

	/**
	 * @return A message telling that the player can't go to this location.
	 */
	public String cannotGoGeneric();

	/**
	 * @return Messages telling the user bumped into a wall.
	 */
	public String[] bumpIntoWall();
}
