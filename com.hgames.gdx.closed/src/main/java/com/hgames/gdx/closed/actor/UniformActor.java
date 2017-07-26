package com.hgames.gdx.closed.actor;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;

/**
 * An actor that draws a uniform Texture.
 * 
 * @author smelC
 */
public class UniformActor<T extends Color> extends Actor {

	protected Texture texture;

	protected final T color;

	protected final float width;
	protected final float height;

	public UniformActor(T color, float width, float height) {
		this.color = color;
		this.width = Math.max(0, width);
		this.height = Math.max(0, height);
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		if (texture == null)
			init();

		final Color save = batch.getColor();
		batch.setColor(color);
		batch.draw(texture, 0, 0, width, height);
		batch.setColor(save);
	}

	public void dispose() {
		if (texture != null)
			texture.dispose();
	}

	private void init() {
		final Pixmap tmp = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
		tmp.setColor(Color.WHITE);
		tmp.fill();
		texture = new Texture(1, 1, Pixmap.Format.RGBA8888);
		texture.draw(tmp, 0, 0);
		tmp.dispose();
	}
}
