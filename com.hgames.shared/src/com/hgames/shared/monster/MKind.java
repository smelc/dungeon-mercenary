package com.hgames.shared.monster;

import com.hgames.shared.Utils;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.gridelement.IInanimateElement.ChestState;
import com.hgames.shared.monster.IGuardable.GuardableKind;

/**
 * The kind of monsters/players.
 * 
 * @author smelC
 */
public enum MKind {
	CHAOS_DOG, GOBLIN, GOBLIN_LEADER, GOBLIN_NECROMANCER, KOBOLD, ORC, ORC_SHAMAN, ORC_WITCH, PLAYER, RAT, RAT_LEADER, SKELETON;

	/**
	 * @return The symbol to display for this kind.
	 */
	public char getSymbol() {
		switch (this) {
		case CHAOS_DOG:
			return 'd';
		case GOBLIN:
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
			return 'g';
		case KOBOLD:
			return 'k';
		case ORC:
		case ORC_SHAMAN:
		case ORC_WITCH:
			return 'o';
		case PLAYER:
			return Constants.AT;
		case RAT:
		case RAT_LEADER:
			return 'r';
		case SKELETON:
			return 's';
		}
		throw Utils.newUnmatchedISE(this);
	}

	public boolean interestedInGuarding(/* @Nullable */IGuardable guardable) {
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
		case GOBLIN_NECROMANCER:
			return gk == GuardableKind.CORPSE;
		case ORC:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PLAYER:
		case CHAOS_DOG:
		case RAT:
		case RAT_LEADER:
		case SKELETON:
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
		case GOBLIN_NECROMANCER:
		case KOBOLD:
		case ORC:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PLAYER:
		case RAT:
		case RAT_LEADER:
		case SKELETON:
			return false;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public boolean isMale() {
		switch (this) {
		case CHAOS_DOG:
		case GOBLIN:
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
		case KOBOLD:
		case ORC:
		case ORC_SHAMAN:
		case PLAYER:
		case RAT:
		case RAT_LEADER:
		case SKELETON:
			return true;
		case ORC_WITCH:
			return false;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public boolean isWaterborn() {
		switch (this) {
		case CHAOS_DOG:
		case GOBLIN:
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
		case KOBOLD:
		case ORC:
		case ORC_SHAMAN:
		case PLAYER:
		case RAT:
		case RAT_LEADER:
		case SKELETON:
		case ORC_WITCH:
			return false;
		}
		throw Utils.newUnmatchedISE(this);
	}
}
