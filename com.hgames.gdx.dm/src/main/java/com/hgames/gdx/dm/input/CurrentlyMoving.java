package com.hgames.gdx.dm.input;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.gridelement.IAnimate;

import squidpony.squidgrid.Direction;

/**
 * @author smelC
 */
public class CurrentlyMoving {

	/**
	 * Class invariant: ({@link #player} == null) == ({@link #dir} == null).
	 */

	/** The player currently moving (if any) */
	private /* @Nullable */ IAnimate player;

	/** Where {@link #player} is moving. */
	private /* @Nullable */ Direction dir;

	private float timeSpentSinceLastContinuousMoveHandling;
	private boolean fst;

	private static final float REQUIRED_DELTA_FOR_HANDLING = 0.125f;

	CurrentlyMoving() {
		/* Nothing to do */
	}

	public boolean isEmpty() {
		return player == null;
	}

			/* @Nullable */ IAnimate getMoving() {
		return player;
	}

			/* @Nullable */ Direction getMovingDirection() {
		return dir;
	}

	void setMoving(IAnimate animate, Direction d) {
		assert animate != null && animate.isPlayer();
		assert d != null;
		player = animate;
		dir = d;
		fst = true;
		timeSpentSinceLastContinuousMoveHandling = 0f;
	}

	void addDeltaTime(float additionalDelta) {
		if (fst) {
			/*
			 * Delta is big, because player wasn't moving before (hence screen
			 * was drawn a long time ago). Hence not counting it to avoid
			 * playing twice when starting the continuous move.
			 */
			fst = false;
			return;
		}
		timeSpentSinceLastContinuousMoveHandling += additionalDelta;
	}

	boolean shouldHandleContinuousMove() {
		final boolean result = REQUIRED_DELTA_FOR_HANDLING <= timeSpentSinceLastContinuousMoveHandling;
		if (!result && Global.EXTRA_DEBUG)
			Global.infoLog(Tags.INPUT,
					"Sum of deltas (" + timeSpentSinceLastContinuousMoveHandling + ") is too small");
		return result;
	}

	void setNotMoving() {
		if (player != null & Global.EXTRA_DEBUG)
			Global.infoLog(Tags.INPUT, "Stopping considering player " + player + " as moving");
		player = null;
		dir = null;
		fst = true;
		timeSpentSinceLastContinuousMoveHandling = 0;
	}

	void resetDelta() {
		timeSpentSinceLastContinuousMoveHandling = 0f;
	}
}
