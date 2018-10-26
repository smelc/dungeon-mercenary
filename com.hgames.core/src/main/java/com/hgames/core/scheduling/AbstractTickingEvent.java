package com.hgames.core.scheduling;

import com.hgames.core.Global;
import com.hgames.core.IRace;
import com.hgames.core.game.Game;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * Event that waits a few ticks before triggering.
 * 
 * @author smelC
 *
 * @param <I>
 * @param <T>
 */
public abstract class AbstractTickingEvent<I extends ILevelIdentifier, T> extends IEvent.Skeleton<I, T> {

	/** 4, 3, 2, 1; or 3, 2, 1; or 2, 1. */
	private int delay;

	private static final int MIN_DELAY = 1;

	private static final long serialVersionUID = -7889512784849703567L;

	protected AbstractTickingEvent(Game<I, T> game, int delay) {
		super(game);
		assert MIN_DELAY <= delay;
		this.delay = Math.max(MIN_DELAY, delay); // Math.max is a defense
	}

	@Override public final int getDelay() { return IRace.BASE_DELAY; }

	@Override
	public final /* @Nullable */ IEvent next() {
		return (!continues() || doItNow()) ? null : withNewDelay(delay - 1);
	}

	@Override
	public final void run() {
		if (Global.DEBUG) Global.infoLog(Tags.SCHEDULING, getClass().getSimpleName() + " is ticking: " + delay);
		if (!continues()) return;
		run0(doItNow());
	}

	/** @param last Whether this is the last tick */
	protected abstract void run0(boolean last);

	/** @return Whether this event is still worth scheduling */
	protected abstract boolean continues();

	protected abstract AbstractTickingEvent<I, T> withNewDelay(int d);

	private final boolean doItNow() {
		/* Not using 0, Scheduler doens't like a 0 delay */
		return delay == MIN_DELAY;
	}

}
