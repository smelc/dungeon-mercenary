package com.hgames.gdx.closed.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;

import squidpony.squidgrid.gui.gdx.UIUtil;
import squidpony.squidgrid.gui.gdx.UIUtil.YMoveKind;

/**
 * @author smelC
 */
public abstract class ArrowsInputListener extends InputListener {

	protected final boolean recognizeLeftRight;

	public ArrowsInputListener() {
		this(false);
	}

	public ArrowsInputListener(boolean recognizeLeftRight) {
		this.recognizeLeftRight = recognizeLeftRight;
	}

	@Override
	public boolean keyDown(InputEvent event, int keycode) {
		/* Approximation */
		return true;
	}

	@Override
	public boolean keyUp(InputEvent event, int keycode) {
		if (keycode == Keys.UP || keycode == Keys.DPAD_UP || keycode == Keys.NUMPAD_8)
			return handleDirection(UIUtil.YMoveKind.UP);
		else if (keycode == Keys.DOWN || keycode == Keys.DPAD_DOWN || keycode == Keys.NUMPAD_2)
			return handleDirection(UIUtil.YMoveKind.DOWN);
		else if (keycode == Keys.PAGE_UP)
			return handleDirection(UIUtil.YMoveKind.PAGE_UP);
		else if (keycode == Keys.PAGE_DOWN)
			return handleDirection(UIUtil.YMoveKind.PAGE_DOWN);
		else if (keycode == Keys.TAB)
			return handleDirection(Gdx.input.isKeyPressed(Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Keys.SHIFT_RIGHT)
					? UIUtil.YMoveKind.UP
					: UIUtil.YMoveKind.DOWN);
		return false;
	}

	@Override
	public boolean keyTyped(InputEvent event, char character) {
		if (MenuShortcutsHelper.VIM_SHORTCUTS) {
			if (character == 'k') {
				handleDirection(UIUtil.YMoveKind.UP);
				return true;
			} else if (character == 'j') {
				handleDirection(UIUtil.YMoveKind.DOWN);
				return true;
			}
			if (recognizeLeftRight) {
				if (character == 'l') {
					handleDirection(UIUtil.YMoveKind.UP);
					return true;
				} else if (character == 'h') {
					handleDirection(UIUtil.YMoveKind.DOWN);
					return true;
				}
			}
		}

		return false;
	}

	protected abstract boolean handleDirection(YMoveKind move);

}
