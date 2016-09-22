package com.hgames.shared.team;

import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimateElement;

/**
 * Each {@link IAnimateElement} (be it a player or a monster) has a team.
 * 
 * @author smelC
 */
public enum Team {
	PLAYER, MONSTERS, NEUTRAL;

	/**
	 * @return The typical number of elements of this team in a level.
	 */
	public int toLevelSize() {
		switch (this) {
		case MONSTERS:
			return 24;
		case PLAYER:
		case NEUTRAL:
			return 1;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public boolean adversaries(Team other) {
		if (this == other)
			return false;
		switch (this) {
		case MONSTERS:
			switch (other) {
			case MONSTERS:
				assert false;
				return false;
			case NEUTRAL:
				return false;
			case PLAYER:
				return true;
			}
			throw Utils.newUnmatchedISE(other);
		case NEUTRAL:
			return false;
		case PLAYER:
			switch (other) {
			case MONSTERS:
				return true;
			case NEUTRAL:
				return false;
			case PLAYER:
				assert false;
				return false;
			}
			throw Utils.newUnmatchedISE(other);
		}
		throw Utils.newUnmatchedISE(this);
	}
}
