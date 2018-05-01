package com.hgames.gdx.closed.panel;

import java.util.List;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.Global;
import com.hgames.core.SerifFontUser;
import com.hgames.core.SizeManager;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.GDXMarkup;

/**
 * The subtype of {@link TightTextMenu} that I should always use for in game
 * menus.
 * 
 * @author smelC
 */
public abstract class InGameMenu<I extends ILevelIdentifier> extends TightTextMenu<Color> implements HPanel {

	protected final GDXGame<I> game;
	protected boolean capturesInput = true;

	protected InGameMenu(GDXGame<I> game) {
		super(new GDXMarkup(), game.getSerifFont(SerifFontUser.IN_GAME_MENU));
		this.game = game;

		final HColorCenter<Color> hcc = game.getColorCenter();
		final SizeManager szm = game.getSizeManager();

		this.bgColor = getBackgroundColor(hcc);
		this.borderColor = getBorderColor(hcc);
		this.borderSize = szm.cellPixelsWidth / 4;
		this.shortcutCharacterColor = hcc.getShortcutColor();
		this.focusColor = hcc.getFocusColor();

		final HAssetManager assetManager = game.gameScreen.getAssetManager();
		ConcreteTextPanel.installScrollPaneStyle(assetManager, scrollPane, szm.cellPixelsWidth, szm.cellPixelsHeight);

		/*
		 * So that we can always bind 'cancel' to it. It gets removed when computing the
		 * last button's shortcut.
		 */
		handleCancelShortcut(true);

		this.scrollPane.addListener(new InputListener() {
			@Override
			public boolean keyDown(InputEvent event, int keycode) {
				/* We want to receive keyUp */
				return true;
			}

			@Override
			public boolean keyUp(InputEvent event, int keycode) {
				if (keycode == Keys.BACK || keycode == Keys.BACKSPACE) {
					InGameMenu.this.cancel();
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
	public final Actor getActor() {
		return scrollPane;
	}

	@Override
	public final boolean isActing() {
		return yScrolling;
	}

	@Override
	public final float getBorderSize() {
		return borderSize;
	}

	@Override
	public void setButtons(List<IColoredString<Color>> text) {
		if (!text.isEmpty() && focusIndex == -1)
			/* The first button */
			focusIndex = getDefaultFocusIndex(text);
		this.alignments = Lists.newUniformArrayList(Integer.valueOf(Align.right), text.size());
		switch (getPanelKind()) {
		case HELP:
		case OTHER_NO_INNER_MARGIN:
			Global.errLog(Tags.MENUS, "Unexpected state in " + getClass().getSimpleName() + " in getBackgroundColor");
			//$FALL-THROUGH$
		case INVENTORY:
			break;
		case CAST:
		case DROP:
		case QUAFF:
		case THROW:
		case OTHER:
			if (!this.alignments.isEmpty())
				/* Align header to left */
				this.alignments.set(0, Integer.valueOf(Align.left));
			break;
		}
		super.setButtons(text);
	}

	@Override
	public boolean isInputCapturing() {
		return capturesInput;
	}

	public void setInputCapturing(boolean val) {
		this.capturesInput = val;
	}

	@Override
	protected void yScrollingCallback() {
		if (!yScrolling) {
			/* No margin required */
			scrollPane.getStyle().background.setRightWidth(0f);
		}
		// else, in the past, we were removing the border all together
		// because border+scrollbar looked bad. But now I find it nice :-)

		super.yScrollingCallback();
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

	@Override
	protected void contributeShortcut(IColoredString<Color> text, int buttonIndex) {
		if (buttonIndex == buttons.size() - 1)
			handleCancelShortcut(false);

		super.contributeShortcut(text, buttonIndex);
	}

	protected abstract void cancel();

	protected abstract int getDefaultFocusIndex(List<IColoredString<Color>> text);

	private void handleCancelShortcut(boolean addToUnbindOrRemove) {
		final IMessages messages = game.getMessages();
		final String cancel = messages.cancel();
		if (cancel.isEmpty()) {
			assert false;
			return;
		}
		final char c = cancel.charAt(0);
		if (addToUnbindOrRemove)
			addUnbindable(c);
		else
			removeUnbindable(c);
	}
}
