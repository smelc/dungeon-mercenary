package com.hgames.core.level.colors;

import com.hgames.core.backend.tiles.Tile;
import com.hgames.lib.Exceptions;

/**
 * @author smelC
 */
class PixelsTheme implements IPixelsTheme {

	protected final ColorTheme theme;

	PixelsTheme(ColorTheme theme) {
		this.theme = theme;
	}

	@Override
	// Code in this method is changed corresponds to code in Tile::isThemeDependent
	public Tile interpret(Tile tile) {
		switch (tile) {
		/* Theme dependent */
		case FLOOR:
			return Tile.FLOOR_GREY_VANILLA;
		case GRASS:
			return Tile.GRASS_GREEN;
		case STAIR_DOWN:
			return Tile.STAIR_DOWN_GREY;
		case STAIR_UP:
			return Tile.STAIR_UP_GREY;
		case VANILLA_WALL:
			return Tile.BOULDER_GREY;
		/* Theme independent but remapped */
		case ARCH:
			return Tile.FENCE_CLOSED;
		case ESCAPE:
			return Tile.FENCE_OPEN;
		/* Theme independent (identity) */
		case ALTAR:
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
			/* Theme independent */
			return tile;
		}
		throw Exceptions.newUnmatchedISE(tile);
	}

}
