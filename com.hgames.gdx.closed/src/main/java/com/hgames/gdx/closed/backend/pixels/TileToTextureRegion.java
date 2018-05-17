package com.hgames.gdx.closed.backend.pixels;

import java.util.EnumMap;
import java.util.Locale;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.hgames.core.Global;
import com.hgames.core.backend.tiles.Tile;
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

	private final EnumMap<Tile, TextureRegion> tile2region;

	public TileToTextureRegion(AssetManager assetManager, TilesMapping mapping) {
		this.assetManager = assetManager;
		this.mapping = mapping;
		this.tile2region = new EnumMap<Tile, TextureRegion>(Tile.class);
	}

	public void dispose() {
		/* Nothing done for nwo */
		// for (TextureRegion region : tile2region.values())
		// region.getTexture().dispose();
	}

	public TextureRegion getTextureRegion(Tile tile) {
		if (tile2region.containsKey(tile))
			/* Loaded already */
			return tile2region.get(tile);
		/* Load it */
		final String tname = tile.name().toLowerCase(Locale.ENGLISH);
		final Bucket bucket = mapping.asMap().get(tname);
		if (bucket == null) {
			Global.errLog(Tags.ASSETS,
					tname + " doesn't correspond to a tile identifier. Valid identifiers are: " + mapping.getNames());
			tile2region.put(tile, null);
			return null;
		}
		if (bucket.file == null) {
			Global.errLog(Tags.ASSETS, "Entry in " + TilesMapping.FILENAME + " specifies no file");
			tile2region.put(tile, null);
			return null;
		}
		final String textureFile = bucket.file;
		assetManager.load(textureFile, Texture.class);
		assetManager.finishLoadingAsset(textureFile);
		final Texture texture = assetManager.get(textureFile, Texture.class);
		if (texture == null) {
			Global.errLog(Tags.ASSETS, "Cannot load texture for tile " + bucket);
			tile2region.put(tile, null);
			return null;
		}
		final TextureRegion region = new TextureRegion(texture, bucket.x, bucket.y, bucket.w, bucket.h);
		tile2region.put(tile, region);
		return region;
	}

}
