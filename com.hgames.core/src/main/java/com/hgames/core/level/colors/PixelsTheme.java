package com.hgames.core.level.colors;

import com.hgames.core.backend.tiles.Tile;

/**
 * @author smelC
 */
public final class PixelsTheme implements IPixelsTheme {

	protected final ColorTheme theme;

	public PixelsTheme(ColorTheme theme) {
		this.theme = theme;
	}

	@Override
	public ColorTheme getColorTheme() {
		return theme;
	}

	@Override
	// Code in this method is changed corresponds to code in Tile::isThemeDependent
	public Tile interpret(Tile tile) {
		switch (tile) {
		/* Theme dependent */
		/* Floors */
		case FLOOR:
			if (theme == ColorTheme.MUD) return Tile.FLOOR_MUD_VANILLA;
			else return Tile.FLOOR_GREY_VANILLA;
		case FLOOR_TAINTED_0:
			if (theme == ColorTheme.MUD) return Tile.FLOOR_MUD_TAINTED_0;
			else return Tile.FLOOR_GREY_TAINTED_0;
		case FLOOR_TAINTED_1:
			if (theme == ColorTheme.MUD) return Tile.FLOOR_MUD_TAINTED_2;
			else return Tile.FLOOR_GREY_TAINTED_2;
		case FLOOR_TAINTED_2:
			if (theme == ColorTheme.MUD) return Tile.FLOOR_MUD_TAINTED_2;
			else return Tile.FLOOR_GREY_TAINTED_2;
		case FLOOR_TAINTED_3:
			if (theme == ColorTheme.MUD) return Tile.FLOOR_MUD_TAINTED_3;
			else return Tile.FLOOR_GREY_TAINTED_3;
		case FLOOR_TAINTED_4:
			if (theme == ColorTheme.MUD) return Tile.FLOOR_MUD_TAINTED_4;
			else return Tile.FLOOR_GREY_TAINTED_4;
		/* Boulders */
		case BOULDER:
			return Tile.BOULDER_GREY;
		/* Grasses */
		case GRASS:
			if (theme == ColorTheme.MUD) return Tile.GRASS_MUD_THEME;
			else return Tile.GRASS_GREEN;
		case GRASS_BORDER_NORTH:
			return Tile.GRASS_GREEN_BORDER_NORTH;
		case GRASS_BORDER_EAST:
			return Tile.GRASS_GREEN_BORDER_EAST;
		case GRASS_BORDER_SOUTH:
			return Tile.GRASS_GREEN_BORDER_SOUTH;
		case GRASS_BORDER_WEST:
			return Tile.GRASS_GREEN_BORDER_WEST;
		case GRASS_BORDER_NORTH_EAST:
			return Tile.GRASS_GREEN_BORDER_NORTH_EAST;
		case GRASS_BORDER_NORTH_WEST:
			return Tile.GRASS_GREEN_BORDER_NORTH_WEST;
		case GRASS_BORDER_SOUTH_WEST:
			return Tile.GRASS_GREEN_BORDER_SOUTH_WEST;
		case GRASS_BORDER_SOUTH_EAST:
			return Tile.GRASS_GREEN_BORDER_SOUTH_EAST;
		case GRASS_BORDER_ALL:
			return Tile.GRASS_GREEN_BORDER_ALL;
		case GRASS_BORDER_EXCEPT_EAST:
			return Tile.GRASS_GREEN_BORDER_EXCEPT_EAST;
		case GRASS_BORDER_EXCEPT_EAST_WEST:
			return Tile.GRASS_GREEN_BORDER_EXCEPT_EAST_WEST;
		case GRASS_BORDER_EXCEPT_WEST:
			return Tile.GRASS_GREEN_BORDER_EXCEPT_WEST;
		case GRASS_BORDER_EXCEPT_SOUTH:
			return Tile.GRASS_GREEN_BORDER_EXCEPT_SOUTH;
		case GRASS_BORDER_EXCEPT_NORTH_SOUTH:
			return Tile.GRASS_GREEN_BORDER_EXCEPT_NORTH_SOUTH;
		case GRASS_BORDER_EXCEPT_NORTH:
			return Tile.GRASS_GREEN_BORDER_EXCEPT_NORTH;
		case GRASS_BORDER_EXCEPT_SOUTH_EAST:
			return Tile.GRASS_GREEN_BORDER_EXCEPT_SOUTH_EAST;
		case GRASS_BORDER_EXCEPT_SOUTH_WEST:
			return Tile.GRASS_GREEN_BORDER_EXCEPT_SOUTH_WEST;
		case GRASS_BORDER_EXCEPT_NORTH_EAST:
			return Tile.GRASS_GREEN_BORDER_EXCEPT_NORTH_EAST;
		case GRASS_BORDER_EXCEPT_NORTH_WEST:
			return Tile.GRASS_GREEN_BORDER_EXCEPT_NORTH_WEST;
		case GRASS_BORDER_EXCEPT_CORNERS:
			return Tile.GRASS_GREEN_BORDER_EXCEPT_CORNERS;
		case GRASS_BORDER_EXCEPT_SOUTH_EAST_WEST:
			return Tile.GRASS_GREEN_BORDER_EXCEPT_SOUTH_EAST_WEST;
		case GRASS_BORDER_EXCEPT_NORTH_SOUTH_WEST:
			return Tile.GRASS_GREEN_BORDER_EXCEPT_NORTH_SOUTH_WEST;
		case GRASS_BORDER_EXCEPT_NORTH_SOUTH_EAST:
			return Tile.GRASS_GREEN_BORDER_EXCEPT_NORTH_SOUTH_EAST;
		case GRASS_BORDER_EXCEPT_NORTH_EAST_WEST:
			return Tile.GRASS_GREEN_BORDER_EXCEPT_NORTH_EAST_WEST;
		case GRASS_BORDER_NORTH_SOUTH:
			return Tile.GRASS_GREEN_BORDER_NORTH_SOUTH;
		case GRASS_BORDER_EAST_WEST:
			return Tile.GRASS_GREEN_BORDER_EAST_WEST;
		/* Stairs */
		case STAIR_DOWN:
			if (theme == ColorTheme.MUD) return Tile.STAIR_DOWN_MUD;
			else return Tile.STAIR_DOWN_GREY;
		case STAIR_UP:
			if (theme == ColorTheme.MUD) return Tile.STAIR_UP_MUD;
			else return Tile.STAIR_UP_GREY;
		/* Walls */
		case VANILLA_WALL:
			return Tile.BOULDER_GREY;
		/* Map to colored walls */
		case WALL_0:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_0;
			else return Tile.WALL_GREY_0;
		case WALL_BORDER_SOUTH_WEST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_BORDER_SOUTH_WEST;
			else return Tile.WALL_GREY_BORDER_SOUTH_WEST;
		case WALL_BORDER_SOUTH:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_BORDER_SOUTH;
			else return Tile.WALL_GREY_BORDER_SOUTH;
		case WALL_BORDER_SOUTH_EAST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_BORDER_SOUTH_EAST;
			else return Tile.WALL_GREY_BORDER_SOUTH_EAST;
		case WALL_BORDER_NORTH_EAST_WEST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_BORDER_NORTH_EAST_WEST;
			else return Tile.WALL_GREY_BORDER_NORTH_EAST_WEST;
		case WALL_BORDER_EAST_WEST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_BORDER_EAST_WEST;
			else return Tile.WALL_GREY_BORDER_EAST_WEST;
		case WALL_BORDER_SOUTH_EAST_WEST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_BORDER_SOUTH_EAST_WEST;
			else return Tile.WALL_GREY_BORDER_SOUTH_EAST_WEST;
		case WALL_BORDER_NORTH_SOUTHEAST_WEST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_BORDER_NORTH_SOUTHEAST_WEST;
			else return Tile.WALL_GREY_BORDER_NORTH_SOUTHEAST_WEST;
		case WALL_BORDER_NORTH_SOUTHWEST_EAST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_BORDER_NORTH_SOUTHWEST_EAST;
			else return Tile.WALL_GREY_BORDER_NORTH_SOUTHWEST_EAST;
		case WALL_BORDER_SOUTH_NORTHEAST_WEST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_BORDER_SOUTH_NORTHEAST_WEST;
			else return Tile.WALL_GREY_BORDER_SOUTH_NORTHEAST_WEST;
		case WALL_BORDER_SOUTH_NORTHWEST_EAST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_BORDER_SOUTH_NORTHWEST_EAST;
			else return Tile.WALL_GREY_BORDER_SOUTH_NORTHWEST_EAST;
		case WALL_BORDER_ALL_CARDINALS:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_BORDER_ALL_CARDINALS;
			else return Tile.WALL_GREY_BORDER_ALL_CARDINALS;
		case WALL_BORDER_NORTH_SOUTHEAST_SOUTHWEST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_BORDER_NORTH_SOUTHEAST_SOUTHWEST;
			else return Tile.WALL_GREY_BORDER_NORTH_SOUTHEAST_SOUTHWEST;
		case WALL_BORDER_NORTHWEST_SOUTHWEST_EAST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_BORDER_NORTHWEST_SOUTHWEST_EAST;
			else return Tile.WALL_GREY_BORDER_NORTHWEST_SOUTHWEST_EAST;
		case WALL_BORDER_NORTHEAST_SOUTHWEST_WEST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_BORDER_NORTHEAST_SOUTHWEST_WEST;
			else return Tile.WALL_GREY_BORDER_NORTHEAST_SOUTHWEST_WEST;
		case WALL_BORDER_SOUTH_NORTHEEAST_NORTHWEST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_BORDER_SOUTH_NORTHEEAST_NORTHWEST;
			else return Tile.WALL_GREY_BORDER_SOUTH_NORTHEEAST_NORTHWEST;
		/* Map tainted to colored tainted walls */
		case WALL_TAINTED_0:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_TAINTED_0;
			else return Tile.WALL_GREY_TAINTED_0;
		case WALL_TAINTED_1:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_TAINTED_1;
			else return Tile.WALL_GREY_TAINTED_1;
		case WALL_TAINTED_2:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_TAINTED_2;
			else return Tile.WALL_GREY_TAINTED_2;
		case WALL_TAINTED_BORDER_ALL_CARDINALS:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_TAINTED_BORDER_ALL_CARDINALS;
			else return Tile.WALL_GREY_TAINTED_BORDER_ALL_CARDINALS;
		case WALL_TAINTED_BORDER_EAST_WEST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_TAINTED_BORDER_EAST_WEST;
			else return Tile.WALL_GREY_TAINTED_BORDER_EAST_WEST;
		case WALL_TAINTED_BORDER_NORTHEAST_SOUTHWEST_WEST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_TAINTED_BORDER_NORTHEAST_SOUTHWEST_WEST;
			else return Tile.WALL_GREY_TAINTED_BORDER_NORTHEAST_SOUTHWEST_WEST;
		case WALL_TAINTED_BORDER_NORTHWEST_SOUTHWEST_EAST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_TAINTED_BORDER_NORTHWEST_SOUTHWEST_EAST;
			else return Tile.WALL_GREY_TAINTED_BORDER_NORTHWEST_SOUTHWEST_EAST;
		case WALL_TAINTED_BORDER_NORTH_EAST_WEST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_TAINTED_BORDER_NORTH_EAST_WEST;
			else return Tile.WALL_GREY_TAINTED_BORDER_NORTH_EAST_WEST;
		case WALL_TAINTED_BORDER_NORTH_SOUTHEAST_SOUTHWEST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_TAINTED_BORDER_NORTH_SOUTHEAST_SOUTHWEST;
			else return Tile.WALL_GREY_TAINTED_BORDER_NORTH_SOUTHEAST_SOUTHWEST;
		case WALL_TAINTED_BORDER_NORTH_SOUTHEAST_WEST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_TAINTED_BORDER_NORTH_SOUTHEAST_WEST;
			else return Tile.WALL_GREY_TAINTED_BORDER_NORTH_SOUTHEAST_WEST;
		case WALL_TAINTED_BORDER_NORTH_SOUTHWEST_EAST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_TAINTED_BORDER_NORTH_SOUTHWEST_EAST;
			else return Tile.WALL_GREY_TAINTED_BORDER_NORTH_SOUTHWEST_EAST;
		case WALL_TAINTED_BORDER_SOUTH_0:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_TAINTED_BORDER_SOUTH_0;
			else return Tile.WALL_GREY_TAINTED_BORDER_SOUTH_0;
		case WALL_TAINTED_BORDER_SOUTH_1:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_TAINTED_BORDER_SOUTH_1;
			else return Tile.WALL_GREY_TAINTED_BORDER_SOUTH_1;
		case WALL_TAINTED_BORDER_SOUTH_2:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_TAINTED_BORDER_SOUTH_2;
			else return Tile.WALL_GREY_TAINTED_BORDER_SOUTH_2;
		case WALL_TAINTED_BORDER_SOUTH_EAST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_TAINTED_BORDER_SOUTH_EAST;
			else return Tile.WALL_GREY_TAINTED_BORDER_SOUTH_EAST;
		case WALL_TAINTED_BORDER_SOUTH_EAST_WEST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_TAINTED_BORDER_SOUTH_EAST_WEST;
			else return Tile.WALL_GREY_TAINTED_BORDER_SOUTH_EAST_WEST;
		case WALL_TAINTED_BORDER_SOUTH_NORTHEAST_WEST:
			return Tile.WALL_GREY_TAINTED_BORDER_SOUTH_NORTHEAST_WEST;
		case WALL_TAINTED_BORDER_SOUTH_NORTHEEAST_NORTHWEST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_TAINTED_BORDER_SOUTH_NORTHEEAST_NORTHWEST;
			else return Tile.WALL_GREY_TAINTED_BORDER_SOUTH_NORTHEEAST_NORTHWEST;
		case WALL_TAINTED_BORDER_SOUTH_NORTHWEST_EAST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_TAINTED_BORDER_SOUTH_NORTHWEST_EAST;
			else return Tile.WALL_GREY_TAINTED_BORDER_SOUTH_NORTHWEST_EAST;
		case WALL_TAINTED_BORDER_SOUTH_WEST:
			if (theme == ColorTheme.MUD) return Tile.WALL_MUD_TAINTED_BORDER_SOUTH_WEST;
			else return Tile.WALL_GREY_TAINTED_BORDER_SOUTH_WEST;
			//$CASES-OMITTED$
		default:
			/* Default clause, yep I take the risk. */
			/* Theme independent:identiy. */
			return tile;
		}
	}

}
