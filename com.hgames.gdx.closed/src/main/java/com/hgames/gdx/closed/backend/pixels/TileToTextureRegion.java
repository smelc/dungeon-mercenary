package com.hgames.gdx.closed.backend.pixels;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.title.HTitle;
import com.hgames.gdx.GDXUtils;
import com.hgames.gdx.closed.assets.AbstractTileToTextureRegion;
import com.hgames.gdx.closed.assets.TilesMapping;

/**
 * A fast mapping from {@link Tile} to {@link TextureRegion}.
 * 
 * @author smelC
 */
public class TileToTextureRegion extends AbstractTileToTextureRegion<Tile> {

	public TileToTextureRegion(AssetManager assetManager, TilesMapping mapping, HTitle<?> title) {
		super(assetManager, mapping, title, Tile.class);
	}

	@Override
	protected Texture generateTexture(Tile tile) {
		switch (tile) {
		/* Generated tiles */
		case CHASM:
			return GDXUtils.createTexture(GDXUtils.newGreyColor(14));
		case FOW:
			return GDXUtils.createTexture(GDXUtils.newColor(0, 0, 0, 150));
		default:
			/* Yep a default clause. I take the risk. */
			/* Not generated */
			return null;
		}
	}

}
