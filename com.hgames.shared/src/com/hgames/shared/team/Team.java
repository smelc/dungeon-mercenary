package com.hgames.shared.team;

import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimateElement;

/**
 * Each {@link IAnimateElement} (be it a player or a monster) has a team.
 * 
 * @author smelC
 */
public enum Team {
	PLAYER, MONSTERS;

	/**
	 * @return The typical number of elements of this team in a level.
	 */
	public int toLevelSize() {
		switch (this) {
		case MONSTERS:
			return 24;
		case PLAYER:
			return 1;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public boolean adversaries(Team other) {
		return this != other;
	}
}
