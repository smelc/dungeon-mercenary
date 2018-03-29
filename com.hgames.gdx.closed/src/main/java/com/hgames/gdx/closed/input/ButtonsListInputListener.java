package com.hgames.gdx.closed.input;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.hgames.core.Global;
import com.hgames.core.mutprimitive.MutableBoolean;
import com.hgames.core.panel.SkeletalButtonsMenu;
import com.hgames.rhogue.Tags;

import squidpony.squidgrid.gui.gdx.UIUtil;

/**
 * Input listener that handles arrow/vim keys in a list of buttons.
 * 
 * @author smelC
 * @param <T>
 */
public abstract class ButtonsListInputListener<T> extends InputListener {

	protected final BitmapFont font;
	protected final SkeletalButtonsMenu<T> helper;

	public ButtonsListInputListener(BitmapFont font, SkeletalButtonsMenu<T> helper) {
		this.font = font;
		this.helper = helper;
	}

	@Override
	public boolean keyDown(InputEvent event, int keycode) {
		/* To receive key up */
		return true;
	}

	@Override
	public boolean keyUp(InputEvent event, int keycode) {
		if (keycode == Keys.UP || keycode == Keys.DPAD_UP || keycode == Keys.NUMPAD_8)
			return handleDirection(UIUtil.YMoveKind.UP);
		else if (keycode == Keys.DOWN || keycode == Keys.DPAD_DOWN || keycode == Keys.NUMPAD_2 || keycode == Keys.TAB)
			return handleDirection(UIUtil.YMoveKind.DOWN);
		else if (keycode == Keys.PAGE_UP)
			return handleDirection(UIUtil.YMoveKind.PAGE_UP);
		else if (keycode == Keys.PAGE_DOWN)
			return handleDirection(UIUtil.YMoveKind.PAGE_DOWN);
		else if (keycode == Keys.ENTER && 0 <= helper.focusIndex) {
			selectedButton(helper.focusIndex);
			return true;
		} else
			return false;
	}

	@Override
	public boolean keyTyped(InputEvent event, char character) {
		boolean result = false;
		if (helper.focusColor != null && 0 <= helper.focusIndex) {
			if (helper.vimShortcuts) {
				if (character == 'k')
					result |= handleDirection(UIUtil.YMoveKind.UP);
				else if (character == 'j')
					result |= handleDirection(UIUtil.YMoveKind.DOWN);
			}
		}

		if (helper.shortcuts == null)
			return result;
		else {
			final Integer idx = helper.shortcuts.get(Character.valueOf(Character.toLowerCase(character)));
			if (idx == null)
				return result;
			else {
				selectedButton(idx.intValue());
				return true;
			}
		}
	}

	protected abstract void selectedButton(int idx);

	protected abstract boolean isScrolling();

	protected abstract /* @Nullable */ ScrollPane getScrollPane();

	protected abstract void displayChanged();

	/**
	 * Method called when the focus got recently changed.
	 * 
	 * @param old
	 *            Affected button.
	 * @param new_
	 *            Affected button.
	 */
	protected abstract void focusChanged(int old, int new_);

	/**
	 * @param mk
	 * @return Whether something was done
	 */
	private boolean handleDirection(UIUtil.YMoveKind mk) {
		int newFocus = -2;
		boolean result = false;
		switch (mk) {
		case DOWN:
		case UP: {
			final boolean up = !mk.isDown();
			final MutableBoolean cycle = MutableBoolean.create(false);
			newFocus = helper.findFocusIndex(up, cycle);
			if (isScrolling()) {
				final ScrollPane scrollPane = getScrollPane();
				final int mult = up ? -1 : 1;
				final float scrollY = scrollPane.getScrollY();
				if (cycle.b)
					/* Like PAGE_DOWN/PAGE_UP */
					scrollPane.setScrollPercentY(-mult);
				else
					/*
					 * We wanna move exactly of the height of one item
					 */
					scrollPane.setScrollY(scrollY + (font.getData().lineHeight * mult));
				result |= true;
			}
			break;
		}
		case PAGE_DOWN:
		case PAGE_UP: {
			final boolean up = !mk.isDown();
			if (isScrolling()) {
				getScrollPane().setScrollPercentY(up ? 0 : 1);
				result |= true;
			}
			newFocus = helper.findFullMoveFocusIndex(up);
			break;
		}
		}

		if (helper.focusColor == null || helper.buttonsBorderColor != null || helper.focusIndex < 0) {
			if (result)
				displayChanged();
			return result;
		}

		if (newFocus < 0) {
			/* Invalid */
			if (result)
				displayChanged();
			return result;
		}

		/* Valid */
		final int oldFocus = helper.focusIndex;
		final int nbChildren = helper.getButtons().size();
		if (0 == nbChildren) {
			Global.errLog(Tags.MENUS, "Cannot switch focused button from " + oldFocus + " to " + helper.focusIndex
					+ ", because there are no children actors. This is a bug.");
		} else {
			if (oldFocus < nbChildren && helper.focusIndex < nbChildren) {
				helper.focusIndex = newFocus;
				/* Can do it */
				focusChanged(oldFocus, newFocus);
				displayChanged();
				result |= true;
			} else {
				Global.errLog(Tags.MENUS, "Cannot switch focused button from " + oldFocus + " to " + helper.focusIndex
						+ ", because valid indexes are [0," + (nbChildren - 1) + "]. This is a bug.");
				return result;
			}
		}
		if (result)
			displayChanged();
		return result;
	}
}