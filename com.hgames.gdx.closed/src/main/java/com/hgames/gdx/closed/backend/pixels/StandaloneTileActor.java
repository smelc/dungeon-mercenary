package com.hgames.gdx.closed.backend.pixels;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.title.HTitle;

/**
 * An actor that displays a {@link StandaloneTileMachine}.
 * 
 * @author smelC
 */
public class StandaloneTileActor extends Actor {

	protected final IPixelsBackend pixelsBackend;
	protected final StandaloneTileMachine tileMachine;

	/**
	 * Constructor to display a machine
	 * 
	 * @param pixelsMapBackend
	 * @param tileMachine
	 */
	public StandaloneTileActor(IPixelsBackend pixelsMapBackend, StandaloneTileMachine tileMachine) {
		this.pixelsBackend = pixelsMapBackend;
		this.tileMachine = tileMachine;
		setRotation(tileMachine.rotation); // setOrigin(Align.center);
	}

	/**
	 * Constructor to display a single tile
	 * 
	 * @param pixelsMapBackend
	 * @param tile
	 */
	public StandaloneTileActor(HTitle<?> title, IPixelsBackend pixelsMapBackend, Tile tile) {
		this.pixelsBackend = pixelsMapBackend;
		this.tileMachine = StandaloneTileMachine.create(title, tile);
		assert tileMachine.rotation == 0;
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		final Color save = batch.getColor();
		/* Required for tinting to work (ColorAction modifies the Actor's color) */
		batch.setColor(this.getColor());
		this.pixelsBackend.drawStack(batch, tileMachine.getStack(), getX(), getY(), getRotation());
		batch.setColor(save);
	}

	public StandaloneTileMachine getTileMachine() {
		return tileMachine;
	}
}