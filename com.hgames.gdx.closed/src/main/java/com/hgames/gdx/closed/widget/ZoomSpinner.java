package com.hgames.gdx.closed.widget;

import static com.hgames.gdx.GDXUtils.createTexture;
import static com.hgames.gdx.GDXUtils.drawRectangle;
import static com.hgames.gdx.GDXUtils.drawRectangleFrame;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.SnapshotArray;
import com.hgames.core.color.HColorCenter;
import com.hgames.gdx.Disposables;
import com.hgames.gdx.GDXUtils;
import com.hgames.gdx.closed.HPanelBuilder;
import com.hgames.gdx.closed.screen.AbstractMenuScreen;

/**
 * @author smelC
 */
public class ZoomSpinner extends Table implements Disposable {

	protected final BitmapFont font;

	/** The enclosing screen */
	protected final AbstractMenuScreen<?> screen;
	protected final Texture texture;

	public ZoomSpinner(AbstractMenuScreen<?> screen, int cellSize) {
		this.screen = screen;
		this.texture = GDXUtils.createTexture(null);

		final HPanelBuilder hpb = screen.getPanelBuilder();
		this.font = hpb.getFontSafely(false, cellSize);

		final float height = cellSize * 4;
		final float width = cellSize;

		setSize(width, height);

		final Label plus = createButton(true);
		plus.setAlignment(Align.center);
		final Label minus = createButton(false);
		processButtonCell(add(plus));
		row();
		final float stripesWidth = width;
		final float stripesHeight = height - plus.getPrefHeight() - minus.getPrefHeight();
		final Stripes stripes = new Stripes(stripesWidth, stripesHeight);
		add(stripes);
		row();
		processButtonCell(add(minus));

		// setDebug(true);
	}

	@Override
	public void dispose() {
		Disposables.safeDispose(texture);
		final SnapshotArray<Actor> children = getChildren();
		for (int i = 0; i < children.size; i++) {
			final Actor actor = children.get(i);
			if (actor instanceof Stripes) {
				final Stripes stripes = (Stripes) actor;
				Disposables.safeDispose(stripes);
			}
		}
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		super.draw(batch, parentAlpha);

		final Color color = screen.getColorCenter().getButtonsMargin();
		drawRectangleFrame(batch, texture, color, getX(), getY(), getWidth(), getHeight());
	}

	protected Label createButton(boolean plusOrMinus) {
		final Label.LabelStyle style = new Label.LabelStyle(font, null);
		style.background = new TextureRegionDrawable(
				new TextureRegion(createTexture(new Color(0.25f, 0.25f, 0.25f, 1.f))));
		final Label label = new Label(plusOrMinus ? "+" : "-", style);
		label.setAlignment(Align.center);
		label.addListener(createButtonListener(plusOrMinus));
		return label;
	}

	protected void processButtonCell(Cell<Label> cell) {
		cell.fill(true, false);
	}

	private EventListener createButtonListener(final boolean plusOrMinus) {
		return new ClickListener() {
			@Override
			public void clicked(InputEvent event, float x, float y) {
				screen.internalResize(plusOrMinus);
				super.clicked(event, x, y);
			}
		};
	}

	private class Stripes extends Actor implements Disposable {

		@SuppressWarnings("hiding")
		private final Texture texture;

		public Stripes(float width, float height) {
			setSize(width, height);
			texture = createTexture(null);
		}

		@Override
		public void dispose() {
			Disposables.safeDispose(texture);
		}

		@Override
		public void draw(Batch batch, float parentAlpha) {
			final Color save = batch.getColor();
			final float width = getWidth();
			final float height = getHeight();
			final int nbStripes = 10;
			final float stripeHeight = height / nbStripes;
			final float x = getX();
			final float starty = getY();
			for (int i = 0; i < nbStripes; i++) {
				setColor(batch, i % 2 == 0);
				final float drawny = starty + (i * stripeHeight);
				drawRectangle(batch, texture, null, x, drawny, width, stripeHeight);
			}
			// Draw lines
			final HColorCenter<Color> hcc = screen.getColorCenter();
			batch.setColor(hcc.getButtonsMargin());
			batch.draw(texture, x, getY(), width, 1);
			batch.draw(texture, x, getY() + height, width, 1);

			// Restore
			batch.setColor(save);

			super.draw(batch, parentAlpha);
		}

		private void setColor(Batch batch, boolean fill) {
			batch.setColor(1f, 1f, 1f, fill ? 0.5f : 0.25f);
		}

	}
}
