package com.hgames.core.team;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.lib.Exceptions;

/**
 * Each {@link IAnimate} (be it a player or a monster) has a team.
 * 
 * @author smelC
 */
public enum Team implements com.hgames.rhogue.team.Team {
	PLAYER,
	/** Animates that follow the monster */
	PLAYER_ALLIES,
	/** Enemies */
	MONSTERS,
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

	@Override
	public boolean adversaries(com.hgames.rhogue.team.Team other_) {
		if (!(other_ instanceof Team))
			return false;
		final Team other = (Team) other_;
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

	@Override
	public boolean allies(com.hgames.rhogue.team.Team other_, boolean considerItselfAsAlly) {
		if (!(other_ instanceof Team))
			return false;
		final Team other = (Team) other_;
		switch (this) {
		case MONSTERS:
			switch (other) {
			case MONSTERS:
				return considerItselfAsAlly;
			case NEUTRAL:
			case PLAYER:
			case PLAYER_ALLIES:
				return false;
			}
			throw Exceptions.newUnmatchedISE(other);
		case NEUTRAL:
			assert other != NEUTRAL;
			return false;
		case PLAYER:
			switch (other) {
			case MONSTERS:
			case NEUTRAL:
				return false;
			case PLAYER:
				return considerItselfAsAlly;
			case PLAYER_ALLIES:
				return true;
			}
			throw Exceptions.newUnmatchedISE(other);
		case PLAYER_ALLIES:
			switch (other) {
			case MONSTERS:
				return false;
			case NEUTRAL:
				return false;
			case PLAYER:
				return true;
			case PLAYER_ALLIES:
				/* Handled before */
				assert false;
				return considerItselfAsAlly;
			}
			throw Exceptions.newUnmatchedISE(other);
		}
		throw Exceptions.newUnmatchedISE(this);

	}

	/**
	 * @param t
	 * @param enemiesOrAllies
	 *            true if true must be returned when {@code this} and {@code t} are
	 *            enemies, false if true must be returned when {@code this} and
	 *            {@code t} are allies.
	 * @param considerItselfAsAlly
	 *            Irrelevant if enemiesOrAllies is true, otherwise whether true must
	 *            be returned if {@code this == t}.
	 * @return Whether {@code this} and {@code t} are enemies or allies.
	 */
	public boolean adversariesOrAllies(Team t, boolean enemiesOrAllies, boolean considerItselfAsAlly) {
		if (enemiesOrAllies)
			return adversaries(t);
		else
			return allies(t, true);
	}
}
