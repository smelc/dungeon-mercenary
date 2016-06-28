package com.hgames.gdx.input;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;

import squidpony.squidgrid.gui.gdx.UIUtil;
import squidpony.squidgrid.gui.gdx.UIUtil.YMoveKind;

/**
 * A listener for arrows and vim shortcuts
 * 
 * @author smelC
 */
public class ScrollPaneInputListener extends InputListener {

	protected final ScrollPane scrollPane;
	protected final boolean vimShortcuts = true;

	public ScrollPaneInputListener(ScrollPane scrollPane) {
		this.scrollPane = scrollPane;
	}

	@Override
	public boolean keyDown(InputEvent event, int keycode) {
		/* To receive key up */
		return true;
	}

	@Override
	public boolean keyUp(InputEvent event, int keycode) {
		final YMoveKind d = UIUtil.YMoveKind.of(keycode, vimShortcuts);
		if (d == null)
			return false;
		else {
			switch (d) {
			case DOWN:
			case UP: {
				handleArrow(!d.isDown());
				return true;
			}
			case PAGE_DOWN:
			case PAGE_UP:
				scrollPane.setScrollPercentY(d.isDown() ? 1 : 0);
				return true;
			}
			throw new IllegalStateException("Unmatched " + YMoveKind.class.getSimpleName() + ": " + d);
		}
	}

	@Override
	public boolean keyTyped(InputEvent event, char character) {
		if (vimShortcuts && (character == 'j' || character == 'k'))
			return true;
		else
			return super.keyTyped(event, character);
	}

	private void handleArrow(boolean up) {
		final float scrollY = scrollPane.getScrollY();
		final int mult = up ? -1 : 1;
		scrollPane.setScrollY(scrollY + (scrollPane.getHeight() * 0.8f * mult));
	}

}
