package com.hgames.gdx.closed.actor;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.BitmapFontCache;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.hgames.core.Global;
import com.hgames.gdx.closed.panel.TextMenu;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.UIUtil;
import squidpony.squidgrid.gui.gdx.UIUtil.CornerStyle;

/**
 * A single button, for occasions where {@link TextMenu} is overkill.
 * 
 * @author smelC
 */
public abstract class HButton<T extends Color> extends Actor {

	protected final IColoredString<T> text;

	private String markuped;

	public BitmapFont font;

	protected final IMarkup<T> markup;

	/**
	 * The number of spaces added to the left and right of text. Must be
	 * {@code >= 0}.
	 */
	public int xspacePadding = 2;

	public /* @Nullable */ CornerStyle cornerStyle;
	public T insideColor;

	public T marginColor;
	public int marginSize;

	protected TextButton delegate;

	private /* @Nullable */ ShapeRenderer renderer;

	public HButton(IColoredString<T> text, /* @ Nullable */ BitmapFont font,
			/* @Nullable */ IMarkup<T> markup) {
		if (0 < xspacePadding) {
			this.text = IColoredString.Impl.create();
			for (int i = 0; i < xspacePadding; i++)
				this.text.append(" ", null);
			this.text.append(text);
		} else
			this.text = text;
		if (0 < xspacePadding) {
			for (int i = 0; i < xspacePadding; i++)
				this.text.append(" ", null);
		}
		this.markup = markup;
		setFont(font);
	}

	public void setFont(BitmapFont font) {
		this.font = font;
		if (font != null && markup != null)
			this.font.getData().markupEnabled |= true;
	}

	/**
	 * Call after initialization, then call {@link #setPosition(float, float)}.
	 */
	public void prepare() {
		markuped = markup == null ? text.toString() : text.presentWithMarkup(markup);

		if (font == null) {
			Global.log(Tags.MENUS, "Font must be set to prepare a " + getClass().getSimpleName(), true);
			return;
		}

		final float delegateWidth = computeDelegateWidth();
		final float delegateHeight = computeDelegateHeight();
		final boolean drawMargin = shouldDrawMargin();
		setWidth(delegateWidth + (drawMargin ? marginSize * 2 : 0));
		setHeight(delegateHeight + (drawMargin ? marginSize * 2 : 0));

		delegate = new TextButton(markuped, new TextButton.TextButtonStyle(null, null, null, font));
		delegate.setSize(delegateWidth, delegateHeight);
		addListener(new InputListener() {
			@Override
			public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
				return true;
			}

			@Override
			public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
				selected();
			}
		});
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		if (delegate == null)
			/* Cannot do */
			return;

		final boolean drawMargin = shouldDrawMargin();

		if (insideColor != null || drawMargin) {
			batch.end();

			final Matrix4 m = batch.getTransformMatrix();
			final ShapeRenderer sr = getRenderer();
			sr.setTransformMatrix(m);
			sr.begin(ShapeType.Filled);

			final float descent = font.getDescent();

			if (drawMargin) {
				UIUtil.drawMarginsAround(sr, delegate.getX(), delegate.getY() + descent, delegate.getWidth(),
						delegate.getHeight(), marginSize, marginColor, cornerStyle, 1f, 1f);
			}

			if (insideColor != null) {
				/* Draw the background */
				/* Without the +1, there's a one pixel offset */
				UIUtil.drawRectangle(sr, delegate.getX(), delegate.getY() + descent, delegate.getWidth(),
						delegate.getHeight() + 1, ShapeType.Filled, insideColor);
			}

			sr.end();
			batch.begin();
		}

		delegate.draw(batch, parentAlpha);
	}

	@Override
	public void act(float delta) {
		if (delegate != null)
			delegate.act(delta);
	}

	@Override
	protected void positionChanged() {
		if (delegate != null) {
			delegate.setPosition(getX() + marginSize, getY() + marginSize);
		}
	}

	/**
	 * What to do when this button is selected.
	 */
	protected abstract void selected();

	protected boolean shouldDrawMargin() {
		return marginColor != null && 0 < marginSize && cornerStyle != null;
	}

	private float computeDelegateWidth() {
		if (font == null)
			return -1;

		final BitmapFontCache cache = font.getCache();
		cache.clear();
		final GlyphLayout layout = cache.addText(markuped, 0, 0);
		final float result = layout.width;
		cache.clear();
		return result;
	}

	private float computeDelegateHeight() {
		if (font == null)
			return -1;
		else
			return font.getLineHeight();
	}

	private ShapeRenderer getRenderer() {
		if (renderer == null)
			renderer = new ShapeRenderer();
		return renderer;
	}

}
