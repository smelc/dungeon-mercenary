package com.hgames.gdx.closed.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.hgames.lib.Exceptions;

import squidpony.squidgrid.gui.gdx.UIUtil.YMoveKind;

/**
 * A listener that forwards concerned events to a {@link ScrollPane}.
 * 
 * @author smelC
 */
public class ScrollPaneInputListener extends ArrowsInputListener {

	protected final ScrollPane scroller;
	protected final boolean vertical;

	/**
	 * @param scroller
	 * @param vertical
	 *            Whether moves should be done vertically or horizontally
	 */
	public ScrollPaneInputListener(ScrollPane scroller, boolean vertical) {
		this.scroller = scroller;
		this.vertical = vertical;
	}

	@Override
	protected boolean handleDirection(YMoveKind move) {
		final boolean res = handleDirection0(move);
		if (res)
			Gdx.graphics.requestRendering();
		return res;
	}

	private boolean handleDirection0(YMoveKind move) {
		switch (move) {
		case DOWN:
			return handleScroll(true);
		case PAGE_DOWN:
			if (vertical)
				scroller.setScrollPercentY(1.f);
			else
				scroller.setScrollPercentX(1.0f);
			return true;
		case PAGE_UP:
			if (vertical)
				scroller.setScrollPercentY(0f);
			else
				scroller.setScrollPercentX(0f);
			return true;
		case UP:
			return handleScroll(false);
		}
		throw Exceptions.newUnmatchedISE(move);
	}

	private boolean handleScroll(boolean downOrUp) {
		final float scroll = scroller.getScrollY();
		final int mult = downOrUp ? 1 : -1;
		final float size = vertical ? scroller.getHeight() : scroller.getWidth();
		final float percent = scroll + (size * 0.8f * mult);
		if (vertical)
			scroller.setScrollY(percent);
		else
			scroller.setScrollX(percent);
		return true;
	}

}
