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
	CHAOS_DOG, GOBLIN, GOBLIN_LEADER, GOBLIN_NECROMANCER, GOBLIN_NINJA, MUD_GOLEM, KOBOLD, ORC, ORC_SHAMAN, ORC_WITCH, PLAYER, RAT, RAT_LEADER, SKELETON, BLACK_SPIDER, PINK_SPIDER, WHITE_SPIDER, URUK_HAI;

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
		case GOBLIN_NINJA:
			return 'g';
		case MUD_GOLEM:
			return 'G';
		case KOBOLD:
			return 'k';
		case ORC:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case URUK_HAI:
			return 'o';
		case PLAYER:
			return Constants.AT;
		case RAT:
		case RAT_LEADER:
			return 'r';
		case SKELETON:
			return 's';
		case BLACK_SPIDER:
		case PINK_SPIDER:
		case WHITE_SPIDER:
			return 'ş';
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
		case GOBLIN_NINJA:
		case MUD_GOLEM:
		case ORC:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case URUK_HAI:
		case PLAYER:
		case CHAOS_DOG:
		case RAT:
		case RAT_LEADER:
		case SKELETON:
		case BLACK_SPIDER:
		case PINK_SPIDER:
		case WHITE_SPIDER:
			return false;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public boolean isNinja() {
		switch (this) {
		case CHAOS_DOG:
		case GOBLIN:
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
		case MUD_GOLEM:
		case KOBOLD:
		case ORC:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case URUK_HAI:
		case PLAYER:
		case RAT:
		case RAT_LEADER:
		case SKELETON:
		case BLACK_SPIDER:
		case PINK_SPIDER:
		case WHITE_SPIDER:
			return false;
		case GOBLIN_NINJA:
			return true;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public boolean isMale() {
		switch (this) {
		case CHAOS_DOG:
		case GOBLIN:
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case MUD_GOLEM:
		case KOBOLD:
		case ORC:
		case ORC_SHAMAN:
		case URUK_HAI:
		case PLAYER:
		case RAT:
		case RAT_LEADER:
		case SKELETON:
			return true;
		case ORC_WITCH:
		case BLACK_SPIDER:
		case PINK_SPIDER:
		case WHITE_SPIDER:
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
		case GOBLIN_NINJA:
		case MUD_GOLEM:
		case KOBOLD:
		case ORC:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case URUK_HAI:
		case PLAYER:
		case RAT:
		case RAT_LEADER:
		case SKELETON:
		case BLACK_SPIDER:
		case PINK_SPIDER:
		case WHITE_SPIDER:
			return false;
		}
		throw Utils.newUnmatchedISE(this);
	}
}
