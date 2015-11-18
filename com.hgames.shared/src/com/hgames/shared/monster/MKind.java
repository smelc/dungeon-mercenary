package com.hgames.shared.monster;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Utils;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.gridelement.IInanimateElement.ChestState;
import com.hgames.shared.monster.IGuardable.GuardableKind;

/**
 * The kind of monsters/players.
 * 
 * @author Clément Hurlin
 */
public enum MKind {
	CHAOS_DOG, GOBLIN, GOBLIN_LEADER, KOBOLD, PLAYER, RAT, RAT_LEADER;

	/**
	 * @return The symbol to display for this kind.
	 */
	public char getSymbol() {
		switch (this) {
		case CHAOS_DOG:
			return 'd';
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

	public boolean interestedInGuarding(@Nullable IGuardable guardable) {
		if (guardable == null)
			return false;

		final GuardableKind gk = guardable.getGuardableKind();

		switch (this) {
		case GOBLIN:
		case GOBLIN_LEADER:
		case KOBOLD:
			switch (gk) {
			case CHEST:
				return ((ChestState) guardable).getItem() != null;
			case CORPSE:
				return false;
			}
			throw Utils.newUnmatchedISE(gk);
		case PLAYER:
		case CHAOS_DOG:
		case RAT:
		case RAT_LEADER:
			return false;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public boolean isChaotic() {
		switch (this) {
		case CHAOS_DOG:
			return true;
		case GOBLIN:
		case GOBLIN_LEADER:
		case KOBOLD:
		case PLAYER:
		case RAT:
		case RAT_LEADER:
			return false;
		}
		throw Utils.newUnmatchedISE(this);
	}
}
