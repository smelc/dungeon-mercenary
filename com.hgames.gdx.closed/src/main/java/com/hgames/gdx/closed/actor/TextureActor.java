package com.hgames.gdx.closed.actor;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;

/**
 * An actor that draws a Texture.
 * 
 * @author smelC
 */
// TODO: move me to com.hgames.gdx
public class TextureActor extends Actor {

	protected final Texture texture;

	/**
	 * @param width
	 * @param height
	 * @param texture
	 *            The texture to use. Should not be null.
	 */
	public TextureActor(float width, float height, Texture texture) {
		this.texture = texture;
		setSize(width, height);
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		final Color save = batch.getColor();
		/* Required for tinting to work (ColorAction modifies the Actor's color) */
		batch.setColor(getColor());
		batch.draw(texture, getX(), getY(), getWidth(), getHeight());
		batch.setColor(save);
	}

}
