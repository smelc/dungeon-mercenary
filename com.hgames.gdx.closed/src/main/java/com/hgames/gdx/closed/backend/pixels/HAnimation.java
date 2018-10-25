package com.hgames.gdx.closed.backend.pixels;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.TileToTextureRegion;

import squidpony.squidmath.Coord;

public class HAnimation<T> extends Animation<T> {

	private static final float FRAME_DURATION = 0.1f;

	/** Where the animation lives, map wise, absolute */
	public final Coord where;
	public boolean on = true;

	/** Where to draw */
	public float x; public float y;

	/** @param where Where the animation lives, in terms of the absolute map */
	private HAnimation(float frameDuration, T[] keyFrames, PlayMode mode, Coord where) {
		super(frameDuration, keyFrames);
		setPlayMode(mode);
		this.where = where;
	}

	public static HAnimation<TextureRegion> create(GDXGame<?> game, Coord where) {
		final HAssetManager ham = game.gameScreen.getAssetManager();
		final TileToTextureRegion<Tile> textures = ham.getTileToTextureRegion(game.getTitle());
		final TextureRegion[] regions = new TextureRegion[9];
		regions[0] = textures.getTextureRegion(Tile.ANIMATION_HIGHLIGHT_0);
		regions[1] = textures.getTextureRegion(Tile.ANIMATION_HIGHLIGHT_1);
		regions[2] = textures.getTextureRegion(Tile.ANIMATION_HIGHLIGHT_2);
		regions[3] = textures.getTextureRegion(Tile.ANIMATION_HIGHLIGHT_3);
		regions[4] = textures.getTextureRegion(Tile.ANIMATION_HIGHLIGHT_4);
		regions[5] = textures.getTextureRegion(Tile.ANIMATION_HIGHLIGHT_5);
		regions[6] = textures.getTextureRegion(Tile.ANIMATION_HIGHLIGHT_6);
		regions[7] = textures.getTextureRegion(Tile.ANIMATION_HIGHLIGHT_7);
		regions[8] = textures.getTextureRegion(Tile.ANIMATION_HIGHLIGHT_8);
		return new HAnimation<TextureRegion>(FRAME_DURATION, regions, PlayMode.LOOP_PINGPONG, where);
	}

}
