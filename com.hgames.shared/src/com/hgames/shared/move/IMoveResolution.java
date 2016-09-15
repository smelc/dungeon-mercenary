package com.hgames.shared.move;

/**
 * Interface describing what happens when a move is tried.
 * 
 * @author smelC
 */
public interface IMoveResolution {

	/**
	 * @return The kind of this resolution. It describes the concrete type of
	 *         {@code this} instance.
	 */
	public Kind getKind();

	/**
	 * @author smelC
	 */
	public static enum Kind {
		/** If the move is authorized. */
		CAN_GO,
		/**
		 * If the move is unauthorized, for an unexplained reason (for monsters
		 * only).
		 */
		CANNOT_GO,
		/**
		 * If a move is impossible, because the player/monster is bumping into a
		 * barrel.
		 */
		BUMP_BARREL,
		/**
		 * If a move is impossible, because the player is bumping into a closed
		 * door.
		 */
		BUMP_CLOSED_DOOR,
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
		BUMP_ANIMATE,
		/** If a pull/push was requested, but it is impossible */
		CANNOT_MOVE_BARREL,
		/** If the 'dive into depths' question must be asked */
		DIVE_INTO_DEPTHS_QUESTION,
		/** If the player chose 'dive into depths' */
		DIVE_INTO_DEPTHS;
	}

}
