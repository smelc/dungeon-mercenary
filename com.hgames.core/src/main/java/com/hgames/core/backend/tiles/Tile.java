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
	/** Armors */
	ARMOR_CHAIN_MAIL, ARMOR_BANDED_MAIL, ARMOR_LEATHER, ARMOR_PLATE, ARMOR_SPLINT_MAIL, ARMOR_STUDDED_LEATHER,
	/** Balls */
	BALL_RED,
	/** Barrel */
	BARREL,
	/** Bench */
	BENCH,
	/** Black spider */
	BLACK_SPIDER,
	/** Blood spatters */
	BLOOD_SPATTER, BLOOD_SPATTER_MORE, BLOOD_SPATTER_MORE_MORE,
	/** Blue knight */
	BLUE_KNIGHT,
	/** Books */
	BOOK_BROWN, BOOK_GREY, BOOK_GREY_RED,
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
	/** Flasks */
	FLASK_BROWN, FLASK_GREY, FLASK_YELLOW, FLASK_PURPLE,
	/** Floors */
	FLOOR, FLOOR_GREY_VANILLA,
	/** Fog of war */
	FOW,
	/** Ghost */
	GHOST,
	/** Gloves */
	GLOVE,
	/** Goblin */
	GOBLIN, GOBLIN_ARCHER, GOBLIN_ASSASSIN, GOBLIN_KING, GOBLIN_NECROMANCER,
	/** Grasses */
	GRASS, GRASS_GREEN,
	/** Gravas */
	GRAVAS,
	/** Green baby dragon */
	GREEN_BABY_DRAGON,
	/** Keys */
	KEY_GREY,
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
	/** Rings */
	RING_BRONZE, RING_CIRCLE_BLUE, RING_CIRCLE_PURPLE, RING_GOLD, RING_SQUARE_RED,
	/** Shields */
	SHIELD_CIRCLE_BROWN, SHIELD_CIRCLE_GREY, SHIELD_RECTANGULAR_RED_YELLOW, SHIELD_TRIANGLE_BLUE_GREY,
	/** Skeleton */
	SKELETON,
	/** Stairs */
	STAIR_DOWN, STAIR_DOWN_GREY, STAIR_UP, STAIR_UP_GREY,
	/** Statue */
	STATUE,
	/** Stones */
	STONE_PRECIOUS_GREY,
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
	WATER_DEEP, WATER_SHALLOW,
	/** Weapons */
	WEAPON_AXE, WEAPON_BOW, WEAPON_BOW_FANCIER, WEAPON_CROSSBOW, WEAPON_CROSSBOW_METAL, WEAPON_DAGGER, WEAPON_FALCHION, WEAPON_GREATAXE, WEAPON_HAMMER, WEAPON_SMALL_AXE, WEAPON_SWORD, WEAPON_WARHAMMER,;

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
		case ARMOR_CHAIN_MAIL:
		case ARMOR_BANDED_MAIL:
		case ARMOR_LEATHER:
		case ARMOR_PLATE:
		case ARMOR_SPLINT_MAIL:
		case ARMOR_STUDDED_LEATHER:
		case BALL_RED:
		case BARREL:
		case BENCH:
		case BLACK_SPIDER:
		case BLOOD_SPATTER:
		case BLOOD_SPATTER_MORE:
		case BLOOD_SPATTER_MORE_MORE:
		case BLUE_KNIGHT:
		case BOOK_BROWN:
		case BOOK_GREY:
		case BOOK_GREY_RED:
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
		case FLASK_BROWN:
		case FLASK_GREY:
		case FLASK_YELLOW:
		case FLASK_PURPLE:
		case FLOOR_GREY_VANILLA:
		case FOW:
		case GHOST:
		case GLOVE:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_NECROMANCER:
		case GRASS_GREEN:
		case GRAVAS:
		case GREEN_BABY_DRAGON:
		case KEY_GREY:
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
		case RING_BRONZE:
		case RING_CIRCLE_BLUE:
		case RING_CIRCLE_PURPLE:
		case RING_GOLD:
		case RING_SQUARE_RED:
		case SHIELD_CIRCLE_BROWN:
		case SHIELD_CIRCLE_GREY:
		case SHIELD_RECTANGULAR_RED_YELLOW:
		case SHIELD_TRIANGLE_BLUE_GREY:
		case SKELETON:
		case STAIR_DOWN_GREY:
		case STAIR_UP_GREY:
		case STATUE:
		case STONE_PRECIOUS_GREY:
		case SWORDMAN_BLUE:
		case TOMB:
		case TORCH:
		case VAMPIRE:
		case WATER_DEEP:
		case WATER_SHALLOW:
		case WEAPON_AXE:
		case WEAPON_BOW:
		case WEAPON_BOW_FANCIER:
		case WEAPON_CROSSBOW:
		case WEAPON_CROSSBOW_METAL:
		case WEAPON_DAGGER:
		case WEAPON_FALCHION:
		case WEAPON_GREATAXE:
		case WEAPON_HAMMER:
		case WEAPON_SMALL_AXE:
		case WEAPON_SWORD:
		case WEAPON_WARHAMMER:
			return false;
		}
		throw Exceptions.newUnmatchedISE(this);
	}
}
