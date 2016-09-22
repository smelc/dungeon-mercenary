package com.hgames.shared.monster;

import com.hgames.shared.Utils;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.gridelement.IInanimateElement.ChestState;
import com.hgames.shared.group.IGroup.GroupKind;
import com.hgames.shared.monster.IGuardable.GuardableKind;

/**
 * The kind of monsters/players.
 * 
 * @author smelC
 */
public enum MKind {
	CHAOS_DOG, WHITE_GHOST, GOBLIN, GOBLIN_LEADER, GOBLIN_NECROMANCER, GOBLIN_NINJA, GREEN_BABY_DRAGON, BLUE_BABY_DRAGON, MUD_GOLEM, KOBOLD, ORC, ORC_SHAMAN, ORC_WITCH, PLAYER, RAT, RAT_LEADER, SKELETON, BLACK_SPIDER, PINK_SPIDER, WHITE_SPIDER, URUK_HAI;

	/**
	 * @return The symbol to display for this kind.
	 */
	public char getSymbol() {
		switch (this) {
		case GREEN_BABY_DRAGON:
		case BLUE_BABY_DRAGON:
			return 'đ'; // big dragon will be 'Đ'
		case CHAOS_DOG:
			return 'd';
		case WHITE_GHOST:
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
		case WHITE_GHOST:
		case GREEN_BABY_DRAGON:
		case BLUE_BABY_DRAGON:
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
		case WHITE_GHOST:
		case GOBLIN:
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
		case GREEN_BABY_DRAGON:
		case BLUE_BABY_DRAGON:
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
		case WHITE_GHOST:
		case GOBLIN:
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GREEN_BABY_DRAGON:
		case BLUE_BABY_DRAGON:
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
		case WHITE_GHOST:
		case GOBLIN:
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GREEN_BABY_DRAGON:
		case BLUE_BABY_DRAGON:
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

	public boolean isDragon() {
		switch (this) {
		case GREEN_BABY_DRAGON:
		case BLUE_BABY_DRAGON:
			return true;
		case BLACK_SPIDER:
		case CHAOS_DOG:
		case WHITE_GHOST:
		case GOBLIN:
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case KOBOLD:
		case MUD_GOLEM:
		case ORC:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PINK_SPIDER:
		case PLAYER:
		case RAT:
		case RAT_LEADER:
		case SKELETON:
		case URUK_HAI:
		case WHITE_SPIDER:
			return false;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public boolean isFlying() {
		switch (this) {
		case BLACK_SPIDER:
		case BLUE_BABY_DRAGON:
		case CHAOS_DOG:
		case GOBLIN:
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GREEN_BABY_DRAGON:
		case KOBOLD:
		case MUD_GOLEM:
		case ORC:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PINK_SPIDER:
		case PLAYER:
		case RAT:
		case RAT_LEADER:
		case SKELETON:
		case URUK_HAI:
		case WHITE_SPIDER:
			return false;
		case WHITE_GHOST:
			return true;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public GroupKind getGroupKind() {
		switch (this) {
		case BLACK_SPIDER:
		case CHAOS_DOG:
		case WHITE_GHOST:
		case BLUE_BABY_DRAGON:
		case GREEN_BABY_DRAGON:
		case KOBOLD:
		case MUD_GOLEM:
		case PINK_SPIDER:
		case PLAYER:
		case SKELETON:
		case WHITE_SPIDER:
			return null;
		case GOBLIN:
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
			return GroupKind.GOBLIN_GROUP;
		case ORC:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case URUK_HAI:
			return GroupKind.ORC_GROUP;
		case RAT:
		case RAT_LEADER:
			return GroupKind.RAT_GROUP;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public DragonColor toDragonColor() {
		switch (this) {
		case GREEN_BABY_DRAGON:
			return DragonColor.GREEN;
		case BLUE_BABY_DRAGON:
			return DragonColor.BLUE;
		case BLACK_SPIDER:
		case CHAOS_DOG:
		case WHITE_GHOST:
		case GOBLIN:
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case KOBOLD:
		case MUD_GOLEM:
		case ORC:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PINK_SPIDER:
		case PLAYER:
		case RAT:
		case RAT_LEADER:
		case SKELETON:
		case URUK_HAI:
		case WHITE_SPIDER:
			throw new IllegalStateException(
					"This monster: " + this + " isn't a dragon. Cannot retrieve its color");
		}
		throw Utils.newUnmatchedISE(this);
	}

	public boolean hasThroat() {
		switch (this) {
		case WHITE_GHOST:
		case BLACK_SPIDER:
		case PINK_SPIDER:
		case RAT:
		case RAT_LEADER:
		case WHITE_SPIDER:
			return false;
		case BLUE_BABY_DRAGON:
		case CHAOS_DOG:
		case GOBLIN:
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GREEN_BABY_DRAGON:
		case KOBOLD:
		case MUD_GOLEM:
		case ORC:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PLAYER:
		case SKELETON:
		case URUK_HAI:
			return true;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public /* @Nullable */ FMKind toFlyingKind() {
		switch (this) {
		case BLACK_SPIDER:
		case BLUE_BABY_DRAGON:
		case CHAOS_DOG:
		case GOBLIN:
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GREEN_BABY_DRAGON:
		case KOBOLD:
		case MUD_GOLEM:
		case ORC:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PINK_SPIDER:
		case PLAYER:
		case RAT:
		case RAT_LEADER:
		case SKELETON:
		case URUK_HAI:
		case WHITE_SPIDER:
			return null;
		case WHITE_GHOST:
			return FMKind.WHITE_GHOST;
		}
		throw Utils.newUnmatchedISE(this);
	}

	/**
	 * The enum of flying monsters.
	 * 
	 * @author smelC
	 */
	@SuppressWarnings("hiding")
	public static enum FMKind {
		WHITE_GHOST;

		public boolean mustBeOnChasmInitially() {
			switch (this) {
			case WHITE_GHOST:
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}
}
