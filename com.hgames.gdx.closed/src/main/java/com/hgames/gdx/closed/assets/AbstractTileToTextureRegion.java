package com.hgames.gdx.closed.assets;

import java.util.EnumMap;
import java.util.Locale;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.hgames.core.Global;
import com.hgames.core.title.HTitle;
import com.hgames.gdx.closed.assets.TilesMapping.Bucket;
import com.hgames.rhogue.Tags;

/**
 * A mapping from some json-described tiles to {@link TextureRegion}.
 * 
 * @author smelC
 * @param <T>
 *            The enumeration of tiles
 */
public abstract class AbstractTileToTextureRegion<T extends Enum<T>> {

	private final AssetManager assetManager;
	private final TilesMapping mapping;
	private final HTitle<?> title;

	/** Tiles whose texture is loaded by {@link #assetManager} */
	private final EnumMap<T, TextureRegion> tile2ManagedRegion;
	/**
	 * Tiles whose texture is created dynamically. I could use {@link Texture} as
	 * value type, but I would then require two retrieving methods, as
	 * {@link TextureRegion} and {@link Texture} do not share a common interface
	 * (even considering {@link Drawable} and {@link TextureRegionDrawable}.
	 */
	private final EnumMap<T, TextureRegion> tile2UnmanagedRegion;

	public AbstractTileToTextureRegion(AssetManager assetManager, TilesMapping mapping, HTitle<?> title,
			Class<T> clazz) {
		this.assetManager = assetManager;
		this.mapping = mapping;
		this.title = title;
		this.tile2ManagedRegion = new EnumMap<T, TextureRegion>(clazz);
		this.tile2UnmanagedRegion = new EnumMap<T, TextureRegion>(clazz);
	}

	public void dispose() {
		for (TextureRegion region : tile2UnmanagedRegion.values())
			region.getTexture().dispose();
		/* So that they get recreated next time (for context loss) */
		tile2UnmanagedRegion.clear();
	}

	public TextureRegion getTextureRegion(T tile) {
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

	protected abstract Texture generateTexture(T tile);

}
