package com.hgames.gdx.closed.assets;

import java.util.EnumMap;
import java.util.Locale;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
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
public class TileToTextureRegion<T extends Enum<T>> implements Disposable {

	private final AssetManager assetManager;
	private final TilesMapping mapping;

	/** Tiles whose texture is loaded by {@link #assetManager} */
	private final EnumMap<T, TextureRegion> tile2ManagedRegion;

	/** The name of the directory where the original file is in assets-to-pack (like "game", "worldmap", etc.) */
	private final String packedDir;

	/** The name of the packed file where the textures are, such as packed/packed_textureX.png */
	private final String packedTexturePath;

	/** The last segment of {@link #packedTexturePath} */
	@SuppressWarnings("unused")
	private final String packedTextureFilename;

	private final TextureAtlas atlas;

	/**
	 * @param assetManager
	 * @param mapping
	 * @param clazz
	 * @param packedDir         The name of the directory containing the source
	 *                          texture (in assets-to-pack), such as {@code game},
	 *                          {@code menus}, etc.
	 * @param packedTexturePath Something like packed/packed_textureX.png
	 * @param atlas
	 */
	public TileToTextureRegion(AssetManager assetManager, TilesMapping mapping, Class<T> clazz,
			String packedDir, String packedTexturePath, TextureAtlas atlas) {
		this.assetManager = assetManager;
		this.mapping = mapping;
		this.tile2ManagedRegion = new EnumMap<T, TextureRegion>(clazz);
		this.packedDir = packedDir;
		this.packedTexturePath = packedTexturePath;
		final int slashIndex = packedTexturePath.lastIndexOf("/");
		this.packedTextureFilename = slashIndex < 0 ? packedTexturePath : packedTexturePath.substring(slashIndex + 1,
				packedTexturePath.length());
		this.atlas = atlas;
	}

	@Override
	public final void dispose() {
		/* Nothing done */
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

		/*
		 * Region must be loaded from disk. Note that we don't generate textures
		 * programmatically anymore, it causes textures swaps.
		 */
		final Bucket bucket = getBucket(tile);
		if (bucket == null) {
			Global.errLog(Tags.ASSETS, getMappingKey(tile)
					+ " doesn't correspond to a tile identifier. Valid identifiers are: " + mapping.getNames());
			tile2ManagedRegion.put(tile, null);
			return null;
		}
		if (bucket.file == null) {
			Global.errLog(Tags.ASSETS, "Entry in " + mapping.getFilepath() + " specifies no file");
			tile2ManagedRegion.put(tile, null);
			return null;
		}
		final String textureFile = packedTexturePath; // bucket.file; <- unpacked case
		assetManager.load(textureFile, Texture.class);
		assetManager.finishLoadingAsset(textureFile);
		final Texture texture = assetManager.get(textureFile, Texture.class);
		if (texture == null) {
			Global.errLog(Tags.ASSETS, "Cannot load texture for tile " + bucket);
			tile2ManagedRegion.put(tile, null);
			return null;
		}
		assert region == null;
		String searched = packedDir + "/" + bucket.file;
		if (searched.endsWith(".png")) searched = searched.substring(0, searched.length() - 4);
		final AtlasRegion atlasRegion = atlas.findRegion(searched);
		if (atlasRegion == null) throw new IllegalStateException("Cannot find AtlasRegion of " + searched);
		region = new TextureRegion(atlasRegion, bucket.x, bucket.y, bucket.w, bucket.h);
		tile2ManagedRegion.put(tile, region);
		return region;
	}

	private String getMappingKey(T tile) {
		return tile.name().toLowerCase(Locale.ROOT);
	}

}
