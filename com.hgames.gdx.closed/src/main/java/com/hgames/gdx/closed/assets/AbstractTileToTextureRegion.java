package com.hgames.gdx.closed.assets;

import java.util.EnumMap;
import java.util.Locale;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.hgames.core.Global;
import com.hgames.gdx.closed.assets.TilesMapping.Bucket;
import com.hgames.rhogue.Tags;

/**
 * A mapping from some json-described tiles to {@link TextureRegion}.
 * 
 * @author smelC
 * @param <T>
 *            The enumeration of tiles
 */
public abstract class AbstractTileToTextureRegion<T extends Enum<T>> implements Disposable {

	private final AssetManager assetManager;
	private final TilesMapping mapping;

	/** Tiles whose texture is loaded by {@link #assetManager} */
	private final EnumMap<T, TextureRegion> tile2ManagedRegion;
	/**
	 * Tiles whose texture is created dynamically. I could use {@link Texture} as
	 * value type, but I would then require two retrieving methods, as
	 * {@link TextureRegion} and {@link Texture} do not share a common interface
	 * (even considering {@link Drawable} and {@link TextureRegionDrawable}.
	 */
	private final EnumMap<T, TextureRegion> tile2UnmanagedRegion;

	public AbstractTileToTextureRegion(AssetManager assetManager, TilesMapping mapping, Class<T> clazz) {
		this.assetManager = assetManager;
		this.mapping = mapping;
		this.tile2ManagedRegion = new EnumMap<T, TextureRegion>(clazz);
		this.tile2UnmanagedRegion = new EnumMap<T, TextureRegion>(clazz);
	}

	@Override
	public final void dispose() {
		for (TextureRegion region : tile2UnmanagedRegion.values())
			region.getTexture().dispose();
		/* So that they get recreated next time (for context loss) */
		tile2UnmanagedRegion.clear();
	}

	public final Bucket getBucket(T tile) {
		final String tname = getMappingKey(tile);
		return mapping.asMap().get(tname);
	}

	public final TextureRegion getTextureRegion(T tile) {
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
		final Bucket bucket = getBucket(tile);
		if (bucket == null) {
			Global.errLog(Tags.ASSETS, getMappingKey(tile)
					+ " doesn't correspond to a tile identifier. Valid identifiers are: " + mapping.getNames());
			tile2ManagedRegion.put(tile, null);
			return null;
		}
		if (bucket.file == null) {
			Global.errLog(Tags.ASSETS, "Entry in " + mapping.getFilename() + " specifies no file");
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

	private String getMappingKey(T tile) {
		return tile.name().toLowerCase(Locale.ROOT);
	}

}
