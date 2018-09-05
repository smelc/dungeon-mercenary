package com.hgames.gdx.closed.backend.pixels;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.backend.tiles.Tile;

/**
 * An actor that displays a {@link StandaloneTileMachine}.
 * 
 * @author smelC
 */
public class StandaloneTileActor extends Actor {

	protected final PixelsMapBackend pixelsMapBackend;
	protected final StandaloneTileMachine tileMachine;

	/**
	 * Constructor to display a machine
	 * 
	 * @param pixelsMapBackend
	 * @param tileMachine
	 */
	public StandaloneTileActor(PixelsMapBackend pixelsMapBackend, StandaloneTileMachine tileMachine) {
		this.pixelsMapBackend = pixelsMapBackend;
		this.tileMachine = tileMachine;
	}

	/**
	 * Constructor to display a single tile
	 * 
	 * @param pixelsMapBackend
	 * @param tile
	 */
	public StandaloneTileActor(PixelsMapBackend pixelsMapBackend, Tile tile) {
		this.pixelsMapBackend = pixelsMapBackend;
		this.tileMachine = StandaloneTileMachine.create(tile);
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		final Color save = batch.getColor();
		/* Required for tinting to work (ColorAction modifies the Actor's color) */
		batch.setColor(this.getColor());
		this.pixelsMapBackend.drawStack(batch, tileMachine.getStack(), getX(), getY(), getRotation());
		batch.setColor(save);
	}

	public StandaloneTileMachine getTileMachine() {
		return tileMachine;
	}
}