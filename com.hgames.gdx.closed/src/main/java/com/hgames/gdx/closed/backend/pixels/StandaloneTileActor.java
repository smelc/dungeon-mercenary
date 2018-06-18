package com.hgames.gdx.closed.backend.pixels;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.hgames.core.backend.tiles.StandaloneTileMachine;

/**
 * @author smelC
 *
 */
public class StandaloneTileActor extends Actor {

	protected final PixelsMapBackend pixelsMapBackend;
	protected final StandaloneTileMachine tileMachine;

	public StandaloneTileActor(PixelsMapBackend pixelsMapBackend, StandaloneTileMachine tileMachine) {
		this.pixelsMapBackend = pixelsMapBackend;
		this.tileMachine = tileMachine;
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		this.pixelsMapBackend.drawStack(batch, tileMachine.getStack(), getX(), getY());
	}

	public StandaloneTileMachine getTileMachine() {
		return tileMachine;
	}
}