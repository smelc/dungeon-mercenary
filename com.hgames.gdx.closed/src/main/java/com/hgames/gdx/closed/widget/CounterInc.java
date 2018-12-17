package com.hgames.gdx.closed.widget;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.hgames.core.color.HColorCenter;

/**
 * A widget that displays + and -
 * 
 * @author smelC
 */
public abstract class CounterInc extends Table {

	public TextButton plus;
	public TextButton minus;

	/**
	 * @param font
	 * 			The font to draw + and -
	 * @param vertical
	 * @param middle
	 * 			The actor to put between + and -, or null
	 */
	public CounterInc(HColorCenter<Color> hcc, BitmapFont font, boolean vertical,
			/*@Nullable*/ Actor middle) {
		this.plus = createButton(hcc, font, true);
		this.minus = createButton(hcc, font, false);
		Cell<?> cell = add(vertical ? plus : minus);
		if (middle != null) { 
			cell = add(middle);
			if (vertical) row();
			else {
				final float pad = font.getSpaceXadvance();
				cell.padLeft(pad); cell.padRight(pad);
			}
		}
		if (vertical) row();
		add(vertical ? minus : plus);

		plus.addListener(new ClickListener() {
			@Override
			public void clicked(InputEvent event, float x, float y) {
				if (plus.isDisabled()) return;
				pressed(true);
			}
		});
		minus.addListener(new ClickListener() {
			@Override
			public void clicked(InputEvent event, float x, float y) {
				if (minus.isDisabled()) return;
				pressed(false);
			}
		});
	}

	public void setDisabledFontColor(Color color) {
		plus.getStyle().disabledFontColor = color;
		minus.getStyle().disabledFontColor = color;
	}

	/** Callback done when a buttons is pressed */
	protected abstract void pressed(boolean plusOrMinus);

	private static TextButton createButton(HColorCenter<Color> hcc, BitmapFont font, boolean plusOrMinus) {
		final TextButtonStyle sty = new TextButtonStyle();
		sty.font = font;
		sty.disabledFontColor = hcc.getDisabledButtonColor();
		final String text = plusOrMinus ? "+" : "-";
		final TextButton result = new TextButton(text, sty);
		return result;
	}

}
