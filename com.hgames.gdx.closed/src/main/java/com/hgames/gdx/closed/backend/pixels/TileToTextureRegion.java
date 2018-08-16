package com.hgames.gdx.closed.backend.pixels;

import static com.hgames.lib.Exceptions.newUnmatchedISE;

import java.util.EnumMap;
import java.util.Locale;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.hgames.core.Global;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.title.HTitle;
import com.hgames.gdx.GDXUtils;
import com.hgames.gdx.closed.assets.TilesMapping;
import com.hgames.gdx.closed.assets.TilesMapping.Bucket;
import com.hgames.rhogue.Tags;

/**
 * A fast mapping from {@link Tile} to {@link TextureRegion}.
 * 
 * @author smelC
 */
public class TileToTextureRegion {

	private final AssetManager assetManager;
	private final TilesMapping mapping;
	private final HTitle<?> title;

	/** Tiles whose texture is loaded by {@link #assetManager} */
	private final EnumMap<Tile, TextureRegion> tile2ManagedRegion;
	/**
	 * Tiles whose texture is created dynamically. I could use {@link Texture} as
	 * value type, but I would then require two retrieving methods, as
	 * {@link TextureRegion} and {@link Texture} do not share a common interface
	 * (even considering {@link Drawable} and {@link TextureRegionDrawable}.
	 */
	private final EnumMap<Tile, TextureRegion> tile2UnmanagedRegion;

	public TileToTextureRegion(AssetManager assetManager, TilesMapping mapping, HTitle<?> title) {
		this.assetManager = assetManager;
		this.mapping = mapping;
		this.title = title;
		this.tile2ManagedRegion = new EnumMap<Tile, TextureRegion>(Tile.class);
		this.tile2UnmanagedRegion = new EnumMap<Tile, TextureRegion>(Tile.class);
	}

	public void dispose() {
		for (TextureRegion region : tile2UnmanagedRegion.values())
			region.getTexture().dispose();
		/* So that they get recreated next time (for context loss) */
		tile2UnmanagedRegion.clear();
	}

	public TextureRegion getTextureRegion(Tile tile) {
		/* Is the region available ? */
		TextureRegion region = tile2ManagedRegion.get(tile);
		if (region != null)
			/* Managed and loaded already */
			return region;
		region = tile2UnmanagedRegion.get(tile);
		if (region != null)
			/* Generated and loaded already */
			return region;

		/* Region must be obtained */

		/* Is is generated? */
		{
			final Texture texture = generateTexture(tile);
			if (texture != null) {
				/* Yes it is generated */
				region = new TextureRegion(texture);
				if (region != null) {
					/* Tile is generated */
					/* Fill cache */
					tile2UnmanagedRegion.put(tile, region);
					return region;
				}
			}
		}

		/* Not generated: Load it from disk */
		final String tname = tile.name().toLowerCase(Locale.ROOT);
		final String tilesMappingFilename = title.getOryxTheme().getTilesMappingFile();
		final Bucket bucket = mapping.asMap(tilesMappingFilename).get(tname);
		if (bucket == null) {
			Global.errLog(Tags.ASSETS,
					tname + " doesn't correspond to a tile identifier. Valid identifiers are: " + mapping.getNames());
			tile2ManagedRegion.put(tile, null);
			return null;
		}
		if (bucket.file == null) {
			Global.errLog(Tags.ASSETS, "Entry in " + tilesMappingFilename + " specifies no file");
			tile2ManagedRegion.put(tile, null);
			return null;
		}
		final String textureFile = bucket.file;
		assetManager.load(textureFile, Texture.class);
		assetManager.finishLoadingAsset(textureFile);
		final Texture texture = assetManager.get(textureFile, Texture.class);
		if (texture == null) {
			Global.errLog(Tags.ASSETS, "Cannot load texture for tile " + bucket);
			tile2ManagedRegion.put(tile, null);
			return null;
		}
		assert region == null;
		region = new TextureRegion(texture, bucket.x, bucket.y, bucket.w, bucket.h);
		tile2ManagedRegion.put(tile, region);
		return region;
	}

	private Texture generateTexture(Tile tile) {
		switch (tile) {
		/* Generated tiles */
		case CHASM:
			return GDXUtils.createTexture(GDXUtils.newGreyColor(14));
		case FOW:
			return GDXUtils.createTexture(GDXUtils.newColor(0, 0, 0, 150));
		/* Non-generated tiles */
		case ALTAR:
		case ARCH:
		case ARMOR_BANDED_MAIL:
		case ARMOR_CHAIN_MAIL:
		case ARMOR_LEATHER:
		case ARMOR_PLATE_ARMOR:
		case ARMOR_HAUBERK:
		case ARMOR_STUDDED_LEATHER:
		case BALL_RED:
		case BARREL:
		case BENCH:
		case BLACK_SPIDER:
		case BLOOD_SPATTER:
		case BLOOD_SPATTER_MORE:
		case BLOOD_SPATTER_MORE_MORE:
		case BLUE_KNIGHT:
		case BOOKSHELF_EMPTY:
		case BOOKSHELF_FILLED:
		case BOOK_BROWN:
		case BOOK_GREY:
		case BOOK_GREY_RED:
		case BOULDER:
		case BOULDER_GREY:
		case BOUNTY_HUNTRESS:
		case BULLET1:
		case CHAOS_DOG:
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
		case FIREBALL1:
		case FIRE_1:
		case FIRE_2:
		case FLASK_BROWN:
		case FLASK_GREY:
		case FLASK_PURPLE:
		case FLASK_YELLOW:
		case FLOOR:
		case FLOOR_GREY_VANILLA:
		case FLOOR_GREY_TAINTED_0:
		case FLOOR_GREY_TAINTED_1:
		case FLOOR_GREY_TAINTED_2:
		case FLOOR_GREY_TAINTED_3:
		case FLOOR_GREY_TAINTED_4:
		case FLOOR_TAINTED_0:
		case FLOOR_TAINTED_1:
		case FLOOR_TAINTED_2:
		case FLOOR_TAINTED_3:
		case FLOOR_TAINTED_4:
		case GHOST:
		case GLOVE:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_NECROMANCER:
		case GRASS:
		case GRASS_BORDER_ALL:
		case GRASS_BORDER_EAST:
		case GRASS_BORDER_EXCEPT_CORNERS:
		case GRASS_BORDER_EXCEPT_EAST:
		case GRASS_BORDER_EXCEPT_EAST_WEST:
		case GRASS_BORDER_EXCEPT_NORTH:
		case GRASS_BORDER_EXCEPT_NORTH_EAST:
		case GRASS_BORDER_EXCEPT_NORTH_EAST_WEST:
		case GRASS_BORDER_EXCEPT_NORTH_SOUTH:
		case GRASS_BORDER_EXCEPT_NORTH_SOUTH_EAST:
		case GRASS_BORDER_EXCEPT_NORTH_SOUTH_WEST:
		case GRASS_BORDER_EXCEPT_NORTH_WEST:
		case GRASS_BORDER_EXCEPT_SOUTH:
		case GRASS_BORDER_EXCEPT_SOUTH_EAST:
		case GRASS_BORDER_EXCEPT_SOUTH_EAST_WEST:
		case GRASS_BORDER_EXCEPT_SOUTH_WEST:
		case GRASS_BORDER_EXCEPT_WEST:
		case GRASS_BORDER_NORTH:
		case GRASS_BORDER_NORTH_EAST:
		case GRASS_BORDER_NORTH_WEST:
		case GRASS_BORDER_SOUTH:
		case GRASS_BORDER_SOUTH_EAST:
		case GRASS_BORDER_SOUTH_WEST:
		case GRASS_BORDER_WEST:
		case GRASS_BORDER_EAST_WEST:
		case GRASS_BORDER_NORTH_SOUTH:
		case GRASS_GREEN:
		case GRASS_GREEN_BORDER_ALL:
		case GRASS_GREEN_BORDER_EAST:
		case GRASS_GREEN_BORDER_EXCEPT_CORNERS:
		case GRASS_GREEN_BORDER_EXCEPT_EAST:
		case GRASS_GREEN_BORDER_EXCEPT_EAST_WEST:
		case GRASS_GREEN_BORDER_EXCEPT_NORTH:
		case GRASS_GREEN_BORDER_EXCEPT_NORTH_EAST:
		case GRASS_GREEN_BORDER_EXCEPT_NORTH_EAST_WEST:
		case GRASS_GREEN_BORDER_EXCEPT_NORTH_SOUTH:
		case GRASS_GREEN_BORDER_EXCEPT_NORTH_SOUTH_EAST:
		case GRASS_GREEN_BORDER_EXCEPT_NORTH_SOUTH_WEST:
		case GRASS_GREEN_BORDER_EXCEPT_NORTH_WEST:
		case GRASS_GREEN_BORDER_EXCEPT_SOUTH:
		case GRASS_GREEN_BORDER_EXCEPT_SOUTH_EAST:
		case GRASS_GREEN_BORDER_EXCEPT_SOUTH_EAST_WEST:
		case GRASS_GREEN_BORDER_EXCEPT_SOUTH_WEST:
		case GRASS_GREEN_BORDER_EXCEPT_WEST:
		case GRASS_GREEN_BORDER_NORTH:
		case GRASS_GREEN_BORDER_NORTH_EAST:
		case GRASS_GREEN_BORDER_NORTH_WEST:
		case GRASS_GREEN_BORDER_SOUTH:
		case GRASS_GREEN_BORDER_SOUTH_EAST:
		case GRASS_GREEN_BORDER_SOUTH_WEST:
		case GRASS_GREEN_BORDER_WEST:
		case GRASS_GREEN_BORDER_EAST_WEST:
		case GRASS_GREEN_BORDER_NORTH_SOUTH:
		case GRASS_PATCH_GREEN_EAST:
		case GRASS_PATCH_GREEN_NORTH:
		case GRASS_PATCH_GREEN_NORTH_EAST:
		case GRASS_PATCH_GREEN_NORTH_EAST_WEST:
		case GRASS_PATCH_GREEN_NORTH_SOUTH_EAST:
		case GRASS_PATCH_GREEN_NORTH_SOUTH_EAST_WEST:
		case GRASS_PATCH_GREEN_NORTH_SOUTH_WEST:
		case GRASS_PATCH_GREEN_NORTH_WEST:
		case GRASS_PATCH_GREEN_SOUTH:
		case GRASS_PATCH_GREEN_SOUTH_EAST:
		case GRASS_PATCH_GREEN_SOUTH_EAST_WEST:
		case GRASS_PATCH_GREEN_SOUTH_WEST:
		case GRASS_PATCH_GREEN_WEST:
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
		case POTION_CIRCLE_HANDLES_GREEN:
		case POTION_CIRCLE_HANDLES_GREY:
		case POTION_CIRCLE_PURPLE:
		case POTION_CIRCLE_RED:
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
		case STAIR_DOWN:
		case STAIR_DOWN_GREY:
		case STAIR_UP:
		case STAIR_UP_GREY:
		case STATUE:
		case STONE_PRECIOUS_GREY:
		case SWORDMAN_BLUE:
		case TOMB:
		case TORCH:
		case VAMPIRE:
		case VANILLA_WALL:
			/* Unthemed walls */
		case WALL_0:
		case WALL_BORDER_SOUTH_WEST:
		case WALL_BORDER_SOUTH:
		case WALL_BORDER_SOUTH_EAST:
		case WALL_BORDER_NORTH_EAST_WEST:
		case WALL_BORDER_EAST_WEST:
		case WALL_BORDER_SOUTH_EAST_WEST:
		case WALL_BORDER_NORTH_SOUTHEAST_WEST:
		case WALL_BORDER_NORTH_SOUTHWEST_EAST:
		case WALL_BORDER_SOUTH_NORTHEAST_WEST:
		case WALL_BORDER_SOUTH_NORTHWEST_EAST:
		case WALL_BORDER_ALL_CARDINALS:
		case WALL_BORDER_NORTH_SOUTHEAST_SOUTHWEST:
		case WALL_BORDER_NORTHWEST_SOUTHWEST_EAST:
		case WALL_BORDER_NORTHEAST_SOUTHWEST_WEST:
		case WALL_BORDER_SOUTH_NORTHEEAST_NORTHWEST:
			/* Grey walls */
		case WALL_GREY_0:
		case WALL_GREY_BORDER_SOUTH_WEST:
		case WALL_GREY_BORDER_SOUTH:
		case WALL_GREY_BORDER_SOUTH_EAST:
		case WALL_GREY_BORDER_NORTH_EAST_WEST:
		case WALL_GREY_BORDER_EAST_WEST:
		case WALL_GREY_BORDER_SOUTH_EAST_WEST:
		case WALL_GREY_BORDER_NORTH_SOUTHEAST_WEST:
		case WALL_GREY_BORDER_NORTH_SOUTHWEST_EAST:
		case WALL_GREY_BORDER_SOUTH_NORTHEAST_WEST:
		case WALL_GREY_BORDER_SOUTH_NORTHWEST_EAST:
		case WALL_GREY_BORDER_ALL_CARDINALS:
		case WALL_GREY_BORDER_NORTH_SOUTHEAST_SOUTHWEST:
		case WALL_GREY_BORDER_NORTHWEST_SOUTHWEST_EAST:
		case WALL_GREY_BORDER_NORTHEAST_SOUTHWEST_WEST:
		case WALL_GREY_BORDER_SOUTH_NORTHEEAST_NORTHWEST:
			/* Grey tainted walls */
		case WALL_GREY_TAINTED_0:
		case WALL_GREY_TAINTED_1:
		case WALL_GREY_TAINTED_2:
		case WALL_GREY_TAINTED_BORDER_SOUTH_WEST:
		case WALL_GREY_TAINTED_BORDER_SOUTH_0:
		case WALL_GREY_TAINTED_BORDER_SOUTH_1:
		case WALL_GREY_TAINTED_BORDER_SOUTH_2:
		case WALL_GREY_TAINTED_BORDER_SOUTH_EAST:
		case WALL_GREY_TAINTED_BORDER_NORTH_EAST_WEST:
		case WALL_GREY_TAINTED_BORDER_EAST_WEST:
		case WALL_GREY_TAINTED_BORDER_SOUTH_EAST_WEST:
		case WALL_GREY_TAINTED_BORDER_NORTH_SOUTHEAST_WEST:
		case WALL_GREY_TAINTED_BORDER_NORTH_SOUTHWEST_EAST:
		case WALL_GREY_TAINTED_BORDER_SOUTH_NORTHEAST_WEST:
		case WALL_GREY_TAINTED_BORDER_SOUTH_NORTHWEST_EAST:
		case WALL_GREY_TAINTED_BORDER_ALL_CARDINALS:
		case WALL_GREY_TAINTED_BORDER_NORTH_SOUTHEAST_SOUTHWEST:
		case WALL_GREY_TAINTED_BORDER_NORTHWEST_SOUTHWEST_EAST:
		case WALL_GREY_TAINTED_BORDER_NORTHEAST_SOUTHWEST_WEST:
		case WALL_GREY_TAINTED_BORDER_SOUTH_NORTHEEAST_NORTHWEST:
			/* Tainted walls */
		case WALL_TAINTED_0:
		case WALL_TAINTED_1:
		case WALL_TAINTED_2:
		case WALL_TAINTED_BORDER_ALL_CARDINALS:
		case WALL_TAINTED_BORDER_EAST_WEST:
		case WALL_TAINTED_BORDER_NORTHEAST_SOUTHWEST_WEST:
		case WALL_TAINTED_BORDER_NORTHWEST_SOUTHWEST_EAST:
		case WALL_TAINTED_BORDER_NORTH_EAST_WEST:
		case WALL_TAINTED_BORDER_NORTH_SOUTHEAST_SOUTHWEST:
		case WALL_TAINTED_BORDER_NORTH_SOUTHEAST_WEST:
		case WALL_TAINTED_BORDER_NORTH_SOUTHWEST_EAST:
		case WALL_TAINTED_BORDER_SOUTH_0:
		case WALL_TAINTED_BORDER_SOUTH_1:
		case WALL_TAINTED_BORDER_SOUTH_2:
		case WALL_TAINTED_BORDER_SOUTH_EAST:
		case WALL_TAINTED_BORDER_SOUTH_EAST_WEST:
		case WALL_TAINTED_BORDER_SOUTH_NORTHEAST_WEST:
		case WALL_TAINTED_BORDER_SOUTH_NORTHEEAST_NORTHWEST:
		case WALL_TAINTED_BORDER_SOUTH_NORTHWEST_EAST:
		case WALL_TAINTED_BORDER_SOUTH_WEST:
			/* Water */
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
			/* Not generated */
			return null;
		}
		throw newUnmatchedISE(tile);
	}

}
