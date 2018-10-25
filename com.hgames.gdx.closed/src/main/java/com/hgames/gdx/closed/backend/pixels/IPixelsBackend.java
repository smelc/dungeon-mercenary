package com.hgames.gdx.closed.backend.pixels;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.backend.tiles.TileStack;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;
import com.hgames.core.level.colors.IPixelsTheme;

/**
 * Core drawing methods for the pixels backend. Map-independent.
 * 
 * @author smelC
 */
public interface IPixelsBackend {

	public Actor createActor(StandaloneTileMachine tiles);

	/**
	 * It is the caller's responsibility to set the actor's size
	 * 
	 * @param item
	 * @return The actor to draw an item.
	 */
	public Actor createStandaloneActor(IAnimate animate);

	/**
	 * It is the caller's responsibility to set the actor's size
	 * 
	 * @param item
	 * @return The actor to draw an item.
	 */
	public Actor createStandaloneActor(Item item);

	public void drawStack(Batch batch, TileStack stack, float x, float y, float rotation);

	/**
	 * Draw a region the size of a cell
	 * 
	 * @param batch
	 * @param region
	 * @param xdrawn
	 * @param ydrawn
	 * @param rotation
	 */
	public void drawTextureRegion(Batch batch, TextureRegion region, float xdrawn, float ydrawn, float rotation);

	public void drawTile(Batch batch, Tile tile_, /* @Nullable */ IPixelsTheme theme_, float xdrawn, float ydrawn);

	/**
	 * @param batch
	 * @param tile_
	 * @param xdrawn
	 * @param ydrawn
	 * @param theme
	 *            To give if at hand, otherwise obtained internally.
	 */
	public void drawTile(Batch batch, Tile tile_, IPixelsTheme theme_, float xdrawn, float ydrawn, float rotation);

}
