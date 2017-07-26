package com.hgames.gdx.closed.actor;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.UIUtil;

/**
 * A button within a menu.
 * 
 * @author smelC
 * @param <T>
 */
public abstract class HInMenuButton<T extends Color> extends TextButton {

	/** The text with which the button was created */
	protected final IColoredString<T> input;

	protected final int buttonIndex;

	/**
	 * @param text
	 * @param textpped
	 *            {@code text} pretty printed
	 * @param style
	 * @param buttonIndex
	 */
	public HInMenuButton(IColoredString<T> text, String textpped, TextButtonStyle style, int buttonIndex) {
		super(textpped, style);
		this.input = text;
		this.buttonIndex = buttonIndex;
	}

	public IColoredString<T> getInitialText() {
		return input;
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		final Matrix4 m = batch.getTransformMatrix();
		batch.end();
		final T insideButtonBGColor = getInsideButtonBGColor();
		if (insideButtonBGColor != null) {
			final ShapeRenderer sr = getRenderer();
			sr.setTransformMatrix(m);
			sr.begin(ShapeType.Filled);
			sr.setColor(insideButtonBGColor);
			/* Without the +1, there's a one pixel gap O_o */
			UIUtil.drawRectangle(sr, getX(), getY(), getWidth(), getHeight() + 1, ShapeType.Filled,
					insideButtonBGColor);
			sr.end();
		}
		{
			final T marginColor;
			if (0 < getButtonMargin()) {
				final T focusColor = getFocusColor();
				if (buttonIndex == getFocusIndex() && focusColor != null)
					marginColor = focusColor;
				else
					marginColor = getButtonsMarginColor();
				drawMarginsAroundButton(marginColor, m);
			}
		}
		batch.begin();
		super.draw(batch, parentAlpha);
	}

	public abstract void recomputeText();

	protected abstract T getInsideButtonBGColor();

	protected abstract ShapeRenderer getRenderer();

	protected abstract float getButtonMargin();

	protected abstract int getFocusIndex();

	protected abstract T getFocusColor();

	protected abstract T getButtonsMarginColor();

	protected abstract void drawMarginsAroundButton(T marginColor, Matrix4 transformMatrix);

}