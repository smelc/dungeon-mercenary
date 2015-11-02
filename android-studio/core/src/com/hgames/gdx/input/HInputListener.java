package com.hgames.gdx.input;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.hgames.shared.SizeManager;

import squidpony.squidgrid.gui.gdx.GroupCombinedPanel;

/**
 * An input listener that forwards to another listener, after translating
 * libgdx's input into squidlib coordinates.
 * 
 * @author Clément Hurlin
 */
public abstract class HInputListener extends InputListener {

	protected final InputListener delegate;

	protected HInputListener(InputListener delegate) {
		this.delegate = delegate;
	}

	@Override
	public void touchDragged(InputEvent event, float x, float y, int pointer) {
		final int tx = translateX(x);
		if (tx < 0)
			return;
		final int ty = translateY(y);
		if (ty < 0)
			return;
		delegate.touchDragged(event, tx, ty, pointer);
	}

	@Override
	public boolean mouseMoved(InputEvent event, float x, float y) {
		final int tx = translateX(x);
		if (tx < 0)
			return false;
		final int ty = translateY(y);
		if (ty < 0)
			return false;
		return delegate.mouseMoved(event, tx, ty);
	}

	@Override
	public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
		final int tx = translateX(x);
		if (tx < 0)
			return;
		final int ty = translateY(y);
		if (ty < 0)
			return;
		delegate.enter(event, tx, ty, pointer, fromActor);
	}

	@Override
	public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
		final int tx = translateX(x);
		if (tx < 0)
			return;
		final int ty = translateY(y);
		if (ty < 0)
			return;
		delegate.exit(event, tx, ty, pointer, toActor);
	}

	@Override
	public boolean scrolled(InputEvent event, float x, float y, int amount) {
		final int tx = translateX(x);
		if (tx < 0)
			return false;
		final int ty = translateY(y);
		if (ty < 0)
			return false;
		return delegate.scrolled(event, tx, ty, amount);
	}

	@Override
	public boolean keyDown(InputEvent event, int keycode) {
		return delegate.keyDown(event, keycode);
	}

	@Override
	public boolean keyUp(InputEvent event, int keycode) {
		return delegate.keyUp(event, keycode);
	}

	@Override
	public boolean keyTyped(InputEvent event, char character) {
		return delegate.keyTyped(event, character);
	}

	@Override
	public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
		final int tx = translateX(x);
		if (tx < 0)
			return false;
		final int ty = translateY(y);
		if (ty < 0)
			return false;
		return delegate.touchDown(event, tx, ty, pointer, button);
	}

	@Override
	public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
		final int tx = translateX(x);
		if (tx < 0)
			return;
		final int ty = translateY(y);
		if (ty < 0)
			return;
		delegate.touchUp(event, tx, ty, pointer, button);
	}

	/**
	 * @return The {@link InputListener} being delegated to.
	 */
	public InputListener getDelegate() {
		return delegate;
	}

	/**
	 * Subclassers can return a negative value to indicate an event that should
	 * not be dispatched.
	 */
	protected int translateX(float x) {
		return MathUtils.floor(x / getCellWidth());
	}

	/**
	 * Subclassers can return a negative value to indicate an event that should
	 * not be dispatched.
	 */
	protected int translateY(float y) {
		/*
		 * libgdx's position is bottom-left relative. But in SquidLib, cells
		 * coordinates are top-left relative. Hence:
		 */
		final int up = MathUtils.floor(y / getCellHeight());
		return getVerticalNumberOfCells() - up;
	}

	protected abstract int getCellWidth();

	protected abstract int getCellHeight();

	/**
	 * @return The number of cells that {@code delegate} contains.
	 */
	protected abstract int getVerticalNumberOfCells();

	/**
	 * @author Clément Hurlin
	 */
	public static abstract class Default extends HInputListener {

		protected final SizeManager szm;

		/**
		 * @param szm
		 * @param delegate
		 *            The delegate to which events (translated in cells
		 *            coordinates) are fowarded.
		 */
		public Default(SizeManager szm, InputListener delegate) {
			super(delegate);
			this.szm = szm;
		}

		@Override
		protected final int getCellWidth() {
			return szm.cellWidth;
		}

		@Override
		protected final int getCellHeight() {
			return szm.cellHeight;
		}

	}

	/**
	 * @author Clément Hurlin
	 */
	public static class ForGroupCombinedPanel extends HInputListener {

		protected final GroupCombinedPanel<?> gcp;

		public ForGroupCombinedPanel(GroupCombinedPanel<?> gcp, InputListener delegate) {
			super(delegate);
			this.gcp = gcp;
		}

		@Override
		protected int getCellWidth() {
			return gcp.cellWidth();
		}

		@Override
		protected int getCellHeight() {
			return gcp.cellHeight();
		}

		@Override
		protected int getVerticalNumberOfCells() {
			return gcp.getGridHeight();
		}

	}
}
