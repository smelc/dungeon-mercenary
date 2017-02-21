package com.hgames.core.dm.scheduling;

import com.hgames.core.dm.game.Game;

/**
 * A placeholder event, because it is safer to replace an event that deleting
 * one, while executing another event.
 * 
 * @author smelC
 */
public class NopEvent implements IEvent {

	private final int delay;

	private static final long serialVersionUID = -6969570950012500630L;

	NopEvent(int delay) {
		this.delay = delay;
	}

	@Override
	public EventKind getEventKind() {
		return EventKind.NOP;
	}

	@Override
	public boolean permanent() {
		return false;
	}

	@Override
	public IEvent next() {
		return null;
	}

	@Override
	public int getDelay() {
		return delay;
	}

	@Override
	public void run() {
		/* Nothing to do */
	}

	@Override
	public IEvent duplicate() {
		return null;
	}

	@Override
	public void setGame(Game<?> game) {
	}

}
