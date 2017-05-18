package com.hgames.core.dm.game;

import com.hgames.rhogue.game.IInputService;

/**
 * @author smelC
 */
public final class InputService extends IInputService.Skeleton {

	protected boolean ignoreScheduling = false;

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
