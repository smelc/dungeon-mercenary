package com.hgames.core.backend.tiles;

import com.hgames.lib.Exceptions;

/**
 * All tiles. Names of members of this enum MUST correspond to entries in
 * {@code tiles_mapping.json}.
 * 
 * @author smelC
 */
public enum Tile {
	/** Altar */
	ALTAR,
	/** Starting arch in DM */
	ARCH,
	/** Barrel */
	BARREL,
	/** Bench */
	BENCH,
	/** Black spider */
	BLACK_SPIDER,
	/** Blue knight */
	BLUE_KNIGHT,
	/** Bookshelves */
	BOOKSHELF_EMPTY, BOOKSHELF_FILLED,
	/** Boulders */
	BOULDER_GREY,
	/** Bounty huntress */
	BOUNTY_HUNTRESS,
	/** Chaos dog */
	CHAOS_DOG,
	/** Chasm */
	CHASM,
	/** Chests */
	CHEST_CLOSED, CHEST_EMPTY, CHEST_FILLED,
	/** Death mage */
	DEATH_MAGE,
	/** Doors */
	DOOR_OPENABLE,
	/** Ending stair in DM */
	ESCAPE,
	/** Eyed circle (use for missing monsters) */
	EYED_CIRCLE,
	/** Lawful fairy */
	FAIRY,
	/** Fences */
	FENCE_CLOSED, FENCE_OPEN,
	/** Floors */
	FLOOR, FLOOR_GREY_VANILLA,
	/** Ghost */
	GHOST,
	/** Goblin */
	GOBLIN, GOBLIN_ARCHER, GOBLIN_ASSASSIN, GOBLIN_KING, GOBLIN_NECROMANCER,
	/** Grasses */
	GRASS, GRASS_GREEN,
	/** Gravas */
	GRAVAS,
	/** Green baby dragon */
	GREEN_BABY_DRAGON,
	/** Kobolds */
	KOBOLD, KOBOLD_WIZARD,
	/** Lich */
	LICH,
	/** Master of rats */
	MASTER_OF_RATS,
	/** Mud Golem */
	MUD_GOLEM,
	/** Ogre */
	OGRE,
	/** Poison blob */
	POISON_BLOB,
	/** Potions */
	POTION_CIRCLE_BLUE, POTION_CIRCLE_GREY, POTION_CIRCLE_RED, POTION_CIRCLE_PURPLE, POTION_CIRCLE_HANDLES_GREEN, POTION_CIRCLE_HANDLES_GREY, POTION_SQUARE_BLUE, POTION_SQUARE_GREEN,
	/** A single sword on a rack */
	RACK_SWORD,
	/** Rat */
	RAT,
	/** Knight */
	RED_KNIGHT,
	/** Skeleton */
	SKELETON,
	/** Stairs */
	STAIR_DOWN, STAIR_DOWN_GREY, STAIR_UP, STAIR_UP_GREY,
	/** Statue */
	STATUE,
	/** Swordman */
	SWORDMAN_BLUE,
	/** A tomb */
	TOMB,
	/** A torch */
	TORCH,
	/** A vanilla wall */
	VANILLA_WALL,
	/** A vampire */
	VAMPIRE,
	/** Waters */
	WATER_DEEP, WATER_SHALLOW;

	/**
	 * @return Whether this tile is a placeholder for other concrete tiles. Such
	 *         tiles do not need to be mapped to a texture.
	 */
	// If this method is changed, PixelsTheme::interpret should be changed too
	public boolean isThemeDependent() {
		switch (this) {
		case FLOOR:
		case GRASS:
		case STAIR_DOWN:
		case STAIR_UP:
		case VANILLA_WALL:
			return true;
		case ALTAR:
		case ARCH:
		case BARREL:
		case BENCH:
		case BLACK_SPIDER:
		case BLUE_KNIGHT:
		case BOOKSHELF_EMPTY:
		case BOOKSHELF_FILLED:
		case BOULDER_GREY:
		case BOUNTY_HUNTRESS:
		case CHAOS_DOG:
		case CHASM:
		case CHEST_CLOSED:
		case CHEST_EMPTY:
		case CHEST_FILLED:
		case DEATH_MAGE:
		case DOOR_OPENABLE:
		case ESCAPE:
		case EYED_CIRCLE:
		case FAIRY:
		case FENCE_CLOSED:
		case FENCE_OPEN:
		case FLOOR_GREY_VANILLA:
		case GHOST:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_NECROMANCER:
		case GRASS_GREEN:
		case GRAVAS:
		case GREEN_BABY_DRAGON:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case LICH:
		case MASTER_OF_RATS:
		case MUD_GOLEM:
		case OGRE:
		case POISON_BLOB:
		case POTION_CIRCLE_BLUE:
		case POTION_CIRCLE_GREY:
		case POTION_CIRCLE_RED:
		case POTION_CIRCLE_PURPLE:
		case POTION_CIRCLE_HANDLES_GREEN:
		case POTION_CIRCLE_HANDLES_GREY:
		case POTION_SQUARE_BLUE:
		case POTION_SQUARE_GREEN:
		case RACK_SWORD:
		case RAT:
		case RED_KNIGHT:
		case SKELETON:
		case STAIR_DOWN_GREY:
		case STAIR_UP_GREY:
		case STATUE:
		case SWORDMAN_BLUE:
		case TOMB:
		case TORCH:
		case VAMPIRE:
		case WATER_DEEP:
		case WATER_SHALLOW:
			return false;
		}
		throw Exceptions.newUnmatchedISE(this);
	}
}
