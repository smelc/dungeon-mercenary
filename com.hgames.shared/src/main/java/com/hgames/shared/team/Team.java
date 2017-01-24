package com.hgames.shared.team;

import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimate;

/**
 * Each {@link IAnimate} (be it a player or a monster) has a team.
 * 
 * @author smelC
 */
public enum Team {
	PLAYER, PLAYER_ALLIES, MONSTERS,
	/** This team is neither the enemy nor ally of any other team */
	NEUTRAL;

	/**
	 * @return The typical number of elements of this team in a level.
	 */
	public int toLevelSize() {
		switch (this) {
		case MONSTERS:
			return 24;
		case PLAYER:
		case PLAYER_ALLIES:
		case NEUTRAL:
			return 1;
		}
		throw Utils.newUnmatchedISE(this);
	}

	/**
	 * @param other
	 * @return Whether {@code this} is an enemy of {@code other}.
	 */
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
			case PLAYER_ALLIES:
				return true;
			}
			throw Utils.newUnmatchedISE(other);
		case NEUTRAL:
			return false;
		case PLAYER:
		case PLAYER_ALLIES:
			switch (other) {
			case MONSTERS:
				return true;
			case NEUTRAL:
				return false;
			case PLAYER:
			case PLAYER_ALLIES:
				return false;
			}
			throw Utils.newUnmatchedISE(other);
		}
		throw Utils.newUnmatchedISE(this);
	}

	public boolean allies(Team other, boolean considerItselfAsAlly) {
		if (considerItselfAsAlly && this == other)
			return true;
		else
			return !this.adversaries(other) && this != NEUTRAL && other != NEUTRAL;
	}

	/**
	 * @param t
	 * @param enemiesOrAllies
	 *            true if true must be returned when {@code this} and {@code t}
	 *            are enemies, false if true must be returned when {@code this}
	 *            and {@code t} are allies.
	 * @param considerItselfAsAlly
	 *            Irrelevant if enemiesOrAllies is true, otherwise whether true
	 *            must be returned if {@code this == t}.
	 * @return Whether {@code this} and {@code t} are enemies or allies.
	 */
	public boolean adversariesOrAllies(Team t, boolean enemiesOrAllies, boolean considerItselfAsAlly) {
		if (enemiesOrAllies)
			return adversaries(t);
		else
			return allies(t, true);
	}
}
