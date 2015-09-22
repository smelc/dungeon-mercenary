package com.hgames.shared.move;

/**
 * Interface describing what happens when a move is tried.
 * 
 * @author Clément Hurlin
 */
public interface IMoveResolution {

	/**
	 * @return The kind of this resolution. It describes the concrete type of
	 *         {@code this} instance.
	 */
	public Kind getKind();

	/**
	 * @author Clément Hurlin
	 */
	public static enum Kind {
		/**
		 * If the move is authorized. It may require a confirmation.
		 */
		CAN_GO,
		/**
		 * If a move is impossible, because the player is bumping into a wall.
		 */
		BUMP_INANIMATE,
		/**
		 * If a move is impossible, because the player is bumping into a rack in
		 * a wall, that has an item.
		 */
		BUMP_INANIMATE_FILLED_RACK,
		/**
		 * If a move is impossible, because the player is bumping into an
		 * ally/enemy.
		 */
		BUMP_ANIMATE
	}

}
