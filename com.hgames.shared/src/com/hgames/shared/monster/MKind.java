package com.hgames.shared.monster;

import com.hgames.shared.Utils;
import com.hgames.shared.grid.Constants;

/**
 * The kind of monsters/players.
 * 
 * @author Clément Hurlin
 */
public enum MKind {
	GOBLIN, GOBLIN_LEADER, KOBOLD, PLAYER, RAT, RAT_LEADER;

	/**
	 * @return The symbol to display for this kind.
	 */
	public char getSymbol() {
		switch (this) {
		case GOBLIN:
		case GOBLIN_LEADER:
			return 'g';
		case KOBOLD:
			return 'k';
		case PLAYER:
			return Constants.AT;
		case RAT:
		case RAT_LEADER:
			return 'r';
		}
		throw Utils.newUnmatchedISE(this);
	}
}
