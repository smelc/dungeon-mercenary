package com.hgames.gdx.closed.actor;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.utils.Align;

import squidpony.squidgrid.gui.gdx.UIUtil;

/**
 * An actor that knows how to draw itself with an arbitrary height
 * (typically because within a {@link ScrollPane}).
 * 
 * @author smelC
 * @param <T>
 */
public abstract class TextActor<T extends Color> extends Actor {

	protected final BitmapFont font;

	/** Do not access directly, use {@link #getRenderer()} */
	private /* @Nullable */ ShapeRenderer renderer;

	public TextActor(BitmapFont font) {
		this.font = font;
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		final float tx = getX();
		final float ty = getY();
		final float twidth = getWidth();
		final float theight = getHeight();

		final float height = getTextHeight();

		final T backgroundColor = getBackgroundColor();

		if (backgroundColor != null) {
			batch.end();

			if (backgroundColor.a < 1f)
				Gdx.gl.glEnable(GL20.GL_BLEND);

			final Matrix4 m = batch.getTransformMatrix();
			final ShapeRenderer sr = getRenderer();
			sr.setTransformMatrix(m);
			sr.begin(ShapeType.Filled);
			sr.setColor(backgroundColor);
			UIUtil.drawRectangle(renderer, tx, ty, twidth, theight, ShapeType.Filled, backgroundColor);
			sr.end();

			batch.begin();
		}

		if (font == null)
			throw new NullPointerException(
					"The font should be set when drawing a " + getClass().getSimpleName());

		float yscroll = getScrollY();

		float hauteur = height;
		final float destx = tx;
		final List<String> typesetText = getTypesetText();
		final int bound = typesetText.size();
		for (int i = 0; i < bound; i++) {
			final String toDisplay = typesetText.get(i);
			final GlyphLayout glyph = font.draw(batch, toDisplay, destx, hauteur + yscroll, 0,
					toDisplay.length(), twidth, Align.left, /* wrap */ true);
			hauteur -= glyph.height;
		}
	}

	protected abstract T getBackgroundColor();

	protected abstract float getTextHeight();
	// Nope:
	// if (font == null)
	// return 0f;
	// final List<String> text = getTypesetText();
	// if (text == null)
	// return 0f;
	// return text.size() * font.getLineHeight();

	protected abstract float getScrollY();

	protected abstract List<String> getTypesetText();

	/**
	 * @return A fresh renderer.
	 */
	protected ShapeRenderer buildRenderer() {
		return new ShapeRenderer();
	}

	/**
	 * @return The renderer to use.
	 */
	protected ShapeRenderer getRenderer() {
		if (renderer == null)
			renderer = buildRenderer();
		return renderer;
	}
}