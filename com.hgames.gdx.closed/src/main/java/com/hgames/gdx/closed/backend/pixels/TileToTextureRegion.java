package com.hgames.gdx.closed.backend.pixels;

import java.util.EnumMap;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.hgames.core.backend.tiles.Tile;

/**
 * A fast mapping from {@link Tile} to {@link TextureRegion}.
 * 
 * @author smelC
 */
public class TileToTextureRegion {

	private final EnumMap<Tile, TextureRegion> tile2region;

	public TileToTextureRegion() {
		this.tile2region = new EnumMap<Tile, TextureRegion>(Tile.class);
	}

	public void dispose() {
		for (TextureRegion region : tile2region.values())
			region.getTexture().dispose();
	}

	public TextureRegion getTextureRegion(Tile tile) {
		return tile2region.get(tile);
	}

}
