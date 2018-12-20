package com.hgames.gdx.closed.widget;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.color.HColorCenter;
import com.hgames.gdx.GDXUtils;
import com.hgames.gdx.closed.HPanelBuilder;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.HAssetManager.NinePatchFlavor;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;
import com.hgames.gdx.closed.screen.AbstractScreen;

/**
 * @author smelC
 */
public abstract class ZoomSpinner extends Table {

	protected final BitmapFont font;

	private final Label plus;
	private final ClickListener plusListener;
	private final Label minus;
	private final ClickListener minusListener;

	/** The enclosing screen */
	protected final AbstractScreen<?, ? extends Color> screen;

	public ZoomSpinner(AbstractScreen<?, ? extends Color> screen, int cellSize) {
		this.screen = screen;

		final HPanelBuilder hpb = screen.getPanelBuilder();
		this.font = hpb.getFontSafely(false, cellSize);

		final float height = cellSize * 4;
		final float width = cellSize;

		setSize(width, height);

		this.plus = createButton(true);
		this.plusListener = (ClickListener) this.plus.getListeners().first();
		this.minus = createButton(false);
		this.minusListener = (ClickListener) this.minus.getListeners().first();
		processButtonCell(add(plus));
		row();
		final float stripesWidth = width;
		final float stripesHeight = height - plus.getPrefHeight() - minus.getPrefHeight();
		final Stripes stripes = new Stripes(stripesWidth, stripesHeight);
		add(stripes);
		row();
		processButtonCell(add(minus));
	}

	public static Table createBorderer(HAssetManager ham, ZoomSpinner zspinner, float pad) {
		final Table borderer = new Table();
		borderer.add(zspinner);
		borderer.setSize(zspinner.getWidth() + pad, zspinner.getHeight() + pad);
		borderer.setBackground(ham.getButtonNinePatch(NinePatchFlavor.TRANS_CENTER));
		return borderer;
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		final HColorCenter<? extends Color> hcc = screen.getColorCenter();
		plus.getStyle().fontColor = plusListener.isOver() ? hcc.getOverColor() : hcc.getWhite();
		minus.getStyle().fontColor = minusListener.isOver() ? hcc.getOverColor() : hcc.getWhite();
		super.draw(batch, parentAlpha);
	}

	protected Label createButton(boolean plusOrMinus) {
		final Label.LabelStyle style = new Label.LabelStyle(font, null);
		{
			final TextureRegion region = screen.getAssetManager().getTextureRegion(TextureKind.PIXMAP);
			style.background = new TextureRegionDrawable(region).tint(new Color(0.25f, 0.25f, 0.25f, 1.f));
		}
		final Label label = new Label(plusOrMinus ? "+" : "-", style);
		label.setAlignment(Align.center);
		label.addListener(createButtonListener(plusOrMinus));
		return label;
	}

	protected void processButtonCell(Cell<Label> cell) {
		cell.fill(true, false);
	}

	private ClickListener createButtonListener(final boolean plusOrMinus) {
		return new ClickListener() {
			@Override
			public void clicked(InputEvent event, float x, float y) {
				zoom(plusOrMinus);
			}
		};
	}

	/** Callback done when + or - is pressed */
	protected abstract void zoom(boolean plusOrMinus);

	private class Stripes extends Actor {

		private final TextureRegion pixmap;
		private final Color black;

		public Stripes(float width, float height) {
			setSize(width, height);
			this.pixmap = screen.getAssetManager().getTextureRegion(TextureKind.PIXMAP);
			this.black = new Color(0, 0, 0, 1);
		}

		@Override
		public void draw(Batch batch, float parentAlpha) {
			final Color save = batch.getColor();

			// Draws over the borderer's border which may slightly transparent
			// on the sides, to avoid lookalike glitches
			GDXUtils.drawActorRectangle(batch, pixmap, black, this);

			final float width = getWidth();
			final float height = getHeight();
			final int nbStripes = 10;
			final float stripeHeight = height / nbStripes;
			final float x = getX();
			final float starty = getY();
			for (int i = 0; i < nbStripes; i++) {
				setColor(batch, i % 2 == 0);
				final float drawny = starty + (i * stripeHeight);
				GDXUtils.drawRectangle(batch, pixmap, null, x, drawny, width, stripeHeight);
			}
			// Draw lines
			final HColorCenter<? extends Color> hcc = screen.getColorCenter();
			batch.setColor(hcc.getButtonsMargin());
			batch.draw(pixmap, x, getY(), width, 1);
			batch.draw(pixmap, x, getY() + height, width, 1);

			// Restore
			batch.setColor(save);

			super.draw(batch, parentAlpha);
		}

		private void setColor(Batch batch, boolean fill) {
			batch.setColor(1f, 1f, 1f, fill ? 0.5f : 0.25f);
		}

	}
}
