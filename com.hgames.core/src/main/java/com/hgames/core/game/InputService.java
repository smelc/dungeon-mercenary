package com.hgames.core.game;

import com.hgames.core.CurrentlyMoving;
import com.hgames.rhogue.game.IInputService;

/**
 * @author smelC
 */
public final class InputService extends IInputService.Skeleton {

	protected boolean ignoreScheduling = false;
	protected final IGame<?, ?> game;

	public InputService(IGame<?, ?> game) {
		this.game = game;
	}

	@Override
	public final void ignoreInput() {
		super.ignoreInput();
		final CurrentlyMoving cm = game.getCurrentlyMoving();
		if (cm != null)
			cm.setNotMoving();
	}

	public void ignoreScheduling() {
		this.ignoreScheduling = true;
	}

	public void considerScheduling() {
		this.ignoreScheduling = false;
	}

	public boolean isIgnoringScheduling() {
		return ignoreScheduling;
	}

	@Override
	public String toString() {
		return super.toString() + " ignoreScheduling=" + ignoreScheduling;
	}

}
