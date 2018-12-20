package com.hgames.gdx.closed.widget;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.SerifFontUser;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.HAssetManager.NinePatchFlavor;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.gdx.closed.panel.HPanel;
import com.hgames.gdx.closed.widget.TextMenu.TextMenuStyle;

import squidpony.panel.IColoredString;

/**
 * A table that wraps text and choices
 * 
 * @author smelC
 * 
 * @see TextMenu
 */
public abstract class TextAndChoicesPanel extends Table implements HPanel {

	public Runnable atClosing;

	protected final PanelKind panelKind;
	protected final Table textMenu;

	/** A convenience constructor */
	public TextAndChoicesPanel(GDXGame<?> game, float width, List<? extends IColoredString<Color>> text,
			List<? extends IColoredString<Color>> buttons, int focusedIdx) {
		this(game.gameScreen.getAssetManager(),
				new TextAndChoicesStyle(game.getSerifFont(SerifFontUser.TEXT_PANEL), width, game.getColorCenter().getOverColor()), text, buttons,
				new MenuShortcutsHelper(game.getColorCenter(), /* horizontal buttons */ false)
						.setFocusedIndex(buttons.size(), focusedIdx));
	}

	/**
	 * @param ham
	 * @param sty
	 * @param text
	 * @param buttons
	 * @param shelper
	 */
	public TextAndChoicesPanel(HAssetManager ham, TextAndChoicesStyle sty, List<? extends IColoredString<Color>> text,
			List<? extends IColoredString<Color>> buttons, MenuShortcutsHelper shelper) {
		// assert !shelper.isVertical();
		this.panelKind = PanelKind.INGAME;

		setBackground(ham.getButtonNinePatch(NinePatchFlavor.VANILLA));

		/* The text */
		final boolean wrap = true;
		final TextPanel textPanel = new TextPanel(sty.font, text, panelKind, wrap);
		textPanel.setWidth(sty.width);
		add(textPanel).align(Align.left).prefWidth(sty.width);

		/* The menu */
		final boolean tightMenu = true;
		this.textMenu = new TextMenu(ham, sty.toTextMenuStyle(tightMenu), buttons, shelper) {

			@Override
			public PanelKind getPanelKind() {
				return panelKind;
			}

			@Override
			public boolean isInputCapturing() {
				return true;
			}

			@Override
			protected void back() {
				TextAndChoicesPanel.this.back();
			}

			@Override
			protected void selectedButton(int idx) {
				TextAndChoicesPanel.this.selectedButton(idx);
			}

		};
		row();
		// Alignment is center by default
		add(textMenu).prefWidth(sty.width);
		float buttonsWidth = 0;
		for (Cell<?> cell : textMenu.getCells())
			buttonsWidth += cell.getPrefWidth();
		final float spacing = (sty.width - buttonsWidth) / (buttons.size() + 1);
		for (Cell<?> cell : textMenu.getCells())
			cell.spaceLeft(spacing).spaceRight(spacing);
		setSize(sty.width, getPrefHeight());
	}

	@Override
	public void dispose() {
		/* Nothing done */
	}

	@Override
	public Runnable getAtClosing() {
		return atClosing;
	}

	@Override
	public final Actor getKeyboardFocus() {
		return textMenu;
	}

	@Override
	public final PanelKind getPanelKind() {
		return panelKind;
	}

	@Override
	public final boolean isInputCapturing() {
		return true;
	}

	@Override
	public final boolean needsBorder() {
		return true;
	}

	protected abstract void back();

	protected abstract void selectedButton(int idx);

	/**
	 * @author smelC
	 */
	public static class TextAndChoicesStyle {

		public final BitmapFont font;
		public final float width;
		// height is not specified, it automatically computed
		public final Color overFontColor;

		public TextAndChoicesStyle(BitmapFont font, float width, Color overFontColor) {
			this.font = font;
			this.width = width;
			this.overFontColor = overFontColor;
		}

		public TextMenuStyle toTextMenuStyle(boolean tight) {
			return new TextMenuStyle(font, width, -1, tight, overFontColor);
		}

	}

}
