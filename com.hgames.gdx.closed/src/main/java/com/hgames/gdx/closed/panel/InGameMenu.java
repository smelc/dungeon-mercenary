package com.hgames.gdx.closed.panel;

import java.util.List;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.hgames.core.Global;
import com.hgames.core.SerifFontUser;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.IGame;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.gdx.closed.widget.TextMenu;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * The subtype of {@link TightTextMenu} that I should always use for in game
 * menus.
 * 
 * @author smelC
 */
public abstract class InGameMenu<I extends ILevelIdentifier> extends TextMenu {

	protected final GDXGame<I> game;
	protected boolean capturesInput = true;

	protected InGameMenu(GDXGame<I> game, List<? extends IColoredString<Color>> buttons, MenuShortcutsHelper shelper) {
		super(game.gameScreen.getAssetManager(), getFont(game), buttons, getSize(getFont(game), buttons, true),
				getSize(getFont(game), buttons, false), true, handleCancelShortcut(game, shelper, true));
		this.game = game;

		final HColorCenter<Color> hcc = game.getColorCenter();

		this.backgroundColor = getBackgroundColor(hcc);
		// this.borderColor = getBorderColor(hcc);

		addListener(new InputListener() {
			@Override
			public boolean keyDown(InputEvent event, int keycode) {
				/* We want to receive keyUp */
				return true;
			}

			@Override
			public boolean keyUp(InputEvent event, int keycode) {
				if (keycode == Keys.BACK || keycode == Keys.BACKSPACE) {
					InGameMenu.this.back();
					return true;
				} else
					return false;
			}
		});
	}

	@Override
	/* Default implementation */
	public PanelKind getPanelKind() {
		return PanelKind.OTHER;
	}

	@Override
	public final boolean isActing() {
		return false;
	}

	// (MENU-LOSS)
	// @Override
	// public void setButtons(List<IColoredString<Color>> text) {
	// if (!text.isEmpty() && focusIndex == -1)
	// /* The first button */
	// focusIndex = getDefaultFocusIndex(text);
	// this.alignments = Lists.newUniformArrayList(Integer.valueOf(Align.right),
	// text.size());
	// switch (getPanelKind()) {
	// case HELP:
	// case OTHER_NO_INNER_MARGIN:
	// Global.errLog(Tags.MENUS, "Unexpected state in " + getClass().getSimpleName()
	// + " in getBackgroundColor");
	// //$FALL-THROUGH$
	// case INVENTORY:
	// break;
	// case CAST:
	// case DROP:
	// case QUAFF:
	// case THROW:
	// case OTHER:
	// if (!this.alignments.isEmpty())
	// /* Align header to left */
	// this.alignments.set(0, Integer.valueOf(Align.left));
	// break;
	// }
	// super.setButtons(text);
	// }

	@Override
	public boolean isInputCapturing() {
		return capturesInput;
	}

	public void setInputCapturing(boolean val) {
		this.capturesInput = val;
	}

	protected Color getBackgroundColor(HColorCenter<Color> hcc) {
		switch (getPanelKind()) {
		case HELP:
		case INVENTORY:
			return hcc.getInventoryBackgroundColor();
		case OTHER_NO_INNER_MARGIN:
			Global.errLog(Tags.MENUS, "Unexpected state in " + getClass().getSimpleName() + " in getBackgroundColor");
			return hcc.getBlack();
		case CAST:
		case DROP:
		case QUAFF:
		case THROW:
		case OTHER:
			return hcc.getActionPanelBackgroundColor();
		}
		throw Utils.newUnmatchedISE(getPanelKind());
	}

	protected /* @Nullable */ Color getBorderColor(HColorCenter<Color> hcc) {
		switch (getPanelKind()) {
		case INVENTORY:
			return hcc.getInventoryBorderColor();
		case HELP:
		case OTHER_NO_INNER_MARGIN:
			Global.errLog(Tags.MENUS, "Unexpected state in " + getClass().getSimpleName() + " in getBorderColor");
			return null;
		case CAST:
		case DROP:
		case QUAFF:
		case THROW:
		case OTHER:
			return hcc.getActionPanelBorderColor();
		}
		throw Utils.newUnmatchedISE(getPanelKind());
	}

	// (MENU-LOSS)
	// @Override
	// protected void contributeShortcut(IColoredString<Color> text, int
	// buttonIndex) {
	// if (buttonIndex == buttons.size() - 1)
	// handleCancelShortcut(false);
	//
	// super.contributeShortcut(text, buttonIndex);
	// }

	/*
	 * So that we can always bind 'cancel' to it. It gets removed when computing the
	 * last button's shortcut.
	 */
	private static MenuShortcutsHelper handleCancelShortcut(@SuppressWarnings("rawtypes") IGame game,
			MenuShortcutsHelper shelper, boolean addToUnbindOrRemove) {
		final IMessages messages = game.getMessages();
		final String cancel = messages.cancel();
		if (cancel.isEmpty()) {
			assert false;
		} else {
			final char c = cancel.charAt(0);
			if (addToUnbindOrRemove)
				shelper.addUnbindable(c);
			else
				shelper.removeUnbindable(c);
		}
		return shelper;
	}

	private static BitmapFont getFont(GDXGame<?> game) {
		return game.getSerifFont(SerifFontUser.IN_GAME_MENU);
	}

	private static float getSize(BitmapFont font, List<? extends IColoredString<Color>> buttons,
			boolean widthOrHeight) {
		if (widthOrHeight) {
			final int nbb = buttons.size();
			float result = 0f;
			for (int i = 0; i < nbb; i++)
				result = Math.max(result, buttons.get(i).width(font));
			return result;
		} else
			return buttons.size() * font.getLineHeight();
	}
}
