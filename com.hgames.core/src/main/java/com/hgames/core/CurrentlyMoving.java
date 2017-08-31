package com.hgames.core;

import com.hgames.rhogue.Tags;

import squidpony.squidgrid.Direction;

/**
 * @author smelC
 */
public class CurrentlyMoving {

	/** Where the player(s) is moving. */
	private /* @Nullable */ Direction dir;

	private float timeSpentSinceLastContinuousMoveHandling;
	private boolean fst;

	private static final float REQUIRED_DELTA_FOR_HANDLING = 0.125f;

	public CurrentlyMoving() {
		/* Nothing to do */
	}

	/** @return Whether {@link #getMovingDirection()} is null. */
	public boolean isEmpty() {
		return dir == null;
	}

	/** @return Whether {@link #getMovingDirection()} is not null. */
	public boolean isMoving() {
		return dir != null;
	}

	public /* @Nullable */ Direction getMovingDirection() {
		return dir;
	}

	public void setMoving(Direction d) {
		if (d == null) {
			assert false;
			return;
		}
		dir = d;
		fst = true;
		timeSpentSinceLastContinuousMoveHandling = 0f;
	}

	public void addDeltaTime(float additionalDelta) {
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

	public boolean shouldHandleContinuousMove() {
		final boolean result = REQUIRED_DELTA_FOR_HANDLING <= timeSpentSinceLastContinuousMoveHandling;
		if (!result && Global.EXTRA_DEBUG)
			Global.infoLog(Tags.INPUT,
					"Sum of deltas (" + timeSpentSinceLastContinuousMoveHandling + ") is too small");
		return result;
	}

	public void setNotMoving() {
		if (dir != null & Global.EXTRA_DEBUG)
			Global.infoLog(Tags.INPUT, "Stopping considering player(s) as moving");
		dir = null;
		fst = true;
		timeSpentSinceLastContinuousMoveHandling = 0;
	}

	public void resetDelta() {
		timeSpentSinceLastContinuousMoveHandling = 0f;
	}
}
