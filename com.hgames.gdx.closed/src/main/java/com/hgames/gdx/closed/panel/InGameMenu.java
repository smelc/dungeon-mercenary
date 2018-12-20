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
import com.hgames.gdx.closed.assets.HAssetManager.NinePatchFlavor;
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
		super(game.gameScreen.getAssetManager(), buildStyle(game, buttons), buttons,
				interceptShortcutsHelper(game, shelper, buttons.size(), true));
		this.game = game;

		/* Subclassers may change it */
		setBackground(game.gameScreen.getAssetManager().getButtonNinePatch(NinePatchFlavor.VANILLA));

		// setDebug(true, true);

		final HColorCenter<Color> hcc = game.getColorCenter();

		if (!tight)
			this.backgroundColor = getBackgroundColor(hcc);
		/* else done with bordering ninepatch (see MenusManager) */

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
		return PanelKind.INGAME;
	}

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
		case CANCEL_CAST_THROW:
		case FULLSCREEN:
			Global.errLog(Tags.MENUS, "Unexpected state in " + getClass().getSimpleName() + " in getBackgroundColor");
			return hcc.getBlack();
		case CAST:
		case DROP:
		case QUAFF:
		case THROW:
		case INGAME:
			return hcc.getActionPanelBackgroundColor();
		}
		throw Utils.newUnmatchedISE(getPanelKind());
	}

	protected /* @Nullable */ Color getBorderColor(HColorCenter<Color> hcc) {
		switch (getPanelKind()) {
		case INVENTORY:
			return hcc.getInventoryBorderColor();
		case CANCEL_CAST_THROW:
		case HELP:
		case FULLSCREEN:
			Global.errLog(Tags.MENUS, "Unexpected state in " + getClass().getSimpleName() + " in getBorderColor");
			return null;
		case CAST:
		case DROP:
		case QUAFF:
		case THROW:
		case INGAME:
			return hcc.getActionPanelBorderColor();
		}
		throw Utils.newUnmatchedISE(getPanelKind());
	}

	private static TextMenuStyle buildStyle(GDXGame<?> game, List<? extends IColoredString<Color>> buttons) {
		final BitmapFont font = getFont(game);
		final float width = getSize(font, buttons, true);
		final float height = getSize(font, buttons, false);
		return new TextMenuStyle(font, width, height, true, game.getColorCenter().getOverColor());
	}

	/*
	 * So that we can always bind 'cancel' to it. It gets removed when computing the
	 * last button's shortcut.
	 */
	private static MenuShortcutsHelper interceptShortcutsHelper(@SuppressWarnings("rawtypes") IGame game,
			MenuShortcutsHelper shelper, int nbb, boolean addToUnbindOrRemove) {
		if (shelper.getFocusedIdx() < 0 && 1 <= nbb)
			/* Not specified. Focus second item by default. */
			shelper.setFocusedIndex(-1, 1);

		final IMessages messages = game.getMessages();
		final String cancel = messages.bundle_get("Cancel");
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
			for (int i = 0; i < nbb; i++) {
				final IColoredString<Color> ics = buttons.get(i);
				assert !ics.toString().contains("\n");
				result = Math.max(result, ics.width(font));
			}
			return result;
		} else
			/* Ignored in TextMenu */
			return -1;
	}
}
