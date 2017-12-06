package com.hgames.core.player;

/**
 * Class to create players when the game starts.
 * 
 * @author smelC
 */
public class PlayerInput {

	protected final com.hgames.core.player.Class clazz;

	/**
	 * @param clazz
	 *            The player's class.
	 */
	public PlayerInput(com.hgames.core.player.Class clazz) {
		this.clazz = clazz;
	}

	/**
	 * @return The player's class.
	 */
	public com.hgames.core.player.Class getClazz() {
		return clazz;
	}

	@Override
	public String toString() {
		return clazz.toString();
	}

}
