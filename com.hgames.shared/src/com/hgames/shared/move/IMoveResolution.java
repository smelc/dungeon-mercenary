package com.hgames.shared.move;

import com.hgames.shared.Utils;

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
		/**
		 * If the move is authorized. It may require a confirmation.
		 */
		CAN_GO,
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
		BUMP_ANIMATE;

		public boolean isBump() {
			switch (this) {
			case BUMP_ANIMATE:
			case BUMP_BARREL:
			case BUMP_CLOSED_DOOR:
			case BUMP_INANIMATE:
			case BUMP_INANIMATE_FILLED_RACK:
				return true;
			case CAN_GO:
				return false;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

}
