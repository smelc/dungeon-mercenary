package com.hgames.gdx.closed.widget;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Button.ButtonStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.hgames.core.color.HColorCenter;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;
import com.hgames.gdx.closed.input.ArrowsInputListener;
import com.hgames.lib.Exceptions;

import squidpony.squidgrid.gui.gdx.UIUtil.YMoveKind;

/**
 * @author smelC
 */
public abstract class BracketsChoices extends Table {

	private final List<String> choices;
	private int currentChoice;

	private final Button leftBracket;
	private final Button rightBracket;
	private final TextButton text;

	public BracketsChoices(HAssetManager ham, BracketsChoicesStyle bsty, List<String> choices, int defaultChoice) {
		this.leftBracket = createBracket(ham, true);
		this.rightBracket = createBracket(ham, false);
		this.choices = choices;

		assert !choices.isEmpty();
		final int nbc = choices.size();
		assert 0 <= defaultChoice && defaultChoice < nbc;
		this.currentChoice = defaultChoice;
		final TextButtonStyle sty = new TextButtonStyle();
		sty.font = bsty.font;
		sty.fontColor = bsty.textColor;
		sty.checkedFontColor = bsty.checkedColor ;
		this.text = new TextButton(choices.get(defaultChoice), sty);

		add(leftBracket);
		leftBracket.addListener(new ClickListener() {
			@Override
			public void clicked(InputEvent event, float x, float y) {
				BracketsChoices.this.clicked(true);
			}
		});
		add(text);
		text.addListener(buildTextButtonInputListener());

		add(rightBracket);
		rightBracket.addListener(new ClickListener() {
			@Override
			public void clicked(InputEvent event, float x, float y) {
				BracketsChoices.this.clicked(false);
			}
		});

		updateDisability();
	}

	public boolean isChecked() {
		return text.isChecked();
	}

	public void setChecked(boolean val) {
		text.setChecked(val);
	}

	/**
	 * @param idx
	 *            The index of the new entry selected. Valid in {@link #choices}.
	 */
	protected abstract void handleSelection(int idx);

	private InputListener buildTextButtonInputListener() {
		return new ArrowsInputListener(true) {

			@Override
			protected boolean handleDirection(YMoveKind move) {
				switch (move) {
				case DOWN:
					clicked(true);
					return true;
				case PAGE_DOWN:
					setNewChoice(0);
					return true;
				case PAGE_UP:
					setNewChoice(choices.size() - 1);
					return true;
				case UP:
					clicked(false);
					return true;
				}
				throw Exceptions.newUnmatchedISE(move);
			}
		};
	}

	private void clicked(boolean leftOrRight) {
		setNewChoice(currentChoice + (leftOrRight ? -1 : 1));
	}

	/**
	 * @param newChoice
	 *            Can be invalid
	 */
	private void setNewChoice(int newChoice) {
		if (newChoice < 0 || choices.size() <= newChoice)
			/* Invalid */
			return;
		final boolean change = currentChoice != newChoice;
		if (!change)
			/* Nothing to do */
			return;

		/* Do it */
		currentChoice = newChoice;
		text.setText(choices.get(currentChoice));
		updateDisability();

		handleSelection(newChoice);
	}

	private void updateDisability() {
		final boolean leftDisabled = currentChoice == 0;
		leftBracket.setDisabled(leftDisabled);

		final boolean rightDisabled = currentChoice == (choices.size() - 1);
		rightBracket.setDisabled(rightDisabled);
	}

	private static Button createBracket(HAssetManager ham, boolean leftOrRight) {
		final ButtonStyle sty = new TextButtonStyle();
		sty.up = ham.getDrawable(leftOrRight ? TextureKind.BRACKET_LEFT : TextureKind.BRACKET_RIGHT);
		sty.disabled = ham
				.getDrawable(leftOrRight ? TextureKind.BRACKET_LEFT_DISABLED : TextureKind.BRACKET_RIGHT_DISABLED);
		final Button result = new Button(sty);
		return result;
	}

	public static class BracketsChoicesStyle {

		public final BitmapFont font;
		public final Color textColor;
		public final Color checkedColor;

		public BracketsChoicesStyle(BitmapFont font, HColorCenter<Color> hcc) {
			this.font = font;
			this.textColor = hcc.getWhite();
			this.checkedColor = hcc.getFocusColor();
		}

	}

}
