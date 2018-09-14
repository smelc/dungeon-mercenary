package com.hgames.gdx.closed.actor;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.Disposable;
import com.hgames.gdx.GDXUtils;

/**
 * An actor that draws a uniform Texture.
 * 
 * @author smelC
 */
public class UniformActor extends Actor implements Disposable {

	protected Texture texture;

	protected final float width;
	protected final float height;

	protected final boolean externallyManaged;

	@Deprecated
	public UniformActor(float width, float height) {
		this(width, height, null);
	}

	/**
	 * @param width
	 * @param height
	 * @param texture
	 *            The texture to use. If null it'll be disposed by this. If not-null
	 *            it is the caller's responsibility to dispose it.
	 */
	public UniformActor(float width, float height, Texture texture) {
		this.width = Math.max(0, width);
		this.height = Math.max(0, height);
		this.texture = texture;
		this.externallyManaged = texture != null;
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		if (texture == null)
			texture = GDXUtils.createTexture(null);

		final Color save = batch.getColor();
		/* Required for tinting to work (ColorAction modifies the Actor's color) */
		batch.setColor(getColor());
		batch.draw(texture, getX(), getY(), width, height);
		batch.setColor(save);
	}

	@Override
	public void dispose() {
		if (!externallyManaged && texture != null)
			texture.dispose();
	}

}
