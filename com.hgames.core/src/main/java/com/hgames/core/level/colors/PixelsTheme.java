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
			/* Theme independent */
			return tile;
		}
		throw Exceptions.newUnmatchedISE(tile);
	}

}
