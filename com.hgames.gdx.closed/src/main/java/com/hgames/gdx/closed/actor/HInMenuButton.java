package com.hgames.gdx.closed.actor;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.hgames.gdx.GDXUtils;

import squidpony.panel.IColoredString;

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

	protected final IColoredString<T> focusedText;
	protected final T insideButtonBGColor;
	protected final float buttonBorder;
	protected final T focusColor;
	protected final T buttonsBorderColor;

	protected /* @Nullable */ Texture texture;

	/**
	 * @param text
	 * @param textpped
	 *            {@code text} pretty printed
	 * @param style
	 * @param buttonIndex
	 */
	public HInMenuButton(IColoredString<T> text, String textpped, TextButtonStyle style, int buttonIndex,
			IColoredString<T> focusedText, T insideButtonBGColor, float buttonMargin, T focusColor,
			T buttonsMarginColor) {
		super(textpped, style);
		this.input = text;
		this.buttonIndex = buttonIndex;
		this.insideButtonBGColor = insideButtonBGColor;
		this.focusedText = focusedText;
		this.buttonBorder = buttonMargin;
		this.focusColor = focusColor;
		this.buttonsBorderColor = buttonsMarginColor;
	}

	public void dispose() {
		if (texture != null)
			texture.dispose();
	}

	public IColoredString<T> getInitialText() {
		return input;
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		final Matrix4 m = batch.getTransformMatrix();
		if (insideButtonBGColor != null) {
			if (texture == null)
				texture = GDXUtils.createTexture(null);
			final Color save = batch.getColor();
			batch.setColor(insideButtonBGColor);
			/* Without the +1, there's a one pixel gap O_o */
			batch.draw(texture, getX(), getY(), getWidth(), getHeight() + 1);
			batch.setColor(save);
		}
		{
			final T marginColor;
			if (0 < buttonBorder) {
				if (buttonIndex == getFocusIndex() && focusColor != null)
					marginColor = focusColor;
				else
					marginColor = buttonsBorderColor;
				drawMarginsAroundButton(batch, marginColor, m);
			}
		}
		super.draw(batch, parentAlpha);
	}

	public abstract void recomputeText();

	/** @return The currently focused button */
	protected abstract int getFocusIndex();

	protected abstract void drawMarginsAroundButton(Batch batch, T marginColor, Matrix4 transformMatrix);

}