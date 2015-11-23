package com.hgames.shared.player;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.AIState;

import squidpony.squidgrid.Direction;

/**
 * XXX CH Delete ME ?
 * 
 * @author Clément Hurlin
 */
public class PlayerAIState implements AIState {

	/**
	 * This is the length of the path to reach the last color. The charge is
	 * effective when this path, minus one cell, has been reached.
	 */
	public static final int CHARGE_LENGTH = 4;

	/**
	 * This array is filled up with a direction when the player moves in the
	 * same direction for successive turns. As soon as he turns, the array is
	 * emptied.
	 */
	protected final Direction[] charge = new Direction[CHARGE_LENGTH];

	private static final long serialVersionUID = 4805273040078912088L;

	/**
	 * A fresh empty instance.
	 */
	public PlayerAIState() {

	}

	public void recordMove(Direction d) {
		for (int i = 0; i < charge.length; i++) {
			final Direction next = charge[i];
			if (next == null) {
				/* Recall move */
				charge[i] = d;
				return;
			} else if (next != d) {
				/* Current charge got cancelled. Delete it. */
				for (int j = 0; j < charge.length; j++)
					charge[j] = null;
				return;
			} else
				assert next == d;
		}
	}

	public @Nullable Direction getLastChargeMove() {
		return charge[0];
	}

	/**
	 * @return {@code true} if the player's last moves are in the same
	 *         direction, for the required amount of turns.
	 */
	public boolean isCharging() {
		if (charge.length == 0)
			return false;

		Direction fst = charge[1];
		if (fst == null)
			/* Charge did not begin yet */
			return false;

		/*
		 * -1, because a charge is ready to be unloaded once there's ONE cell
		 * where the color increases (i.e. the last cell of the gradient).
		 */
		for (int i = 1; i < charge.length - 1; i++) {
			if (charge[i] != fst)
				/* Charge is not finished */
				return false;
		}

		return true;
	}

	public boolean isChargeInProgress() {
		return charge[0] != null;
	}

	public boolean chargeJustStarted() {
		return charge[0] != null && charge[1] == null;
	}

	/**
	 * @return The number of steps to finish the charge, or {@code 0} if
	 *         charging.
	 */
	public int getRemainingSteps() {
		int res = 0;
		for (int i = charge.length - 1; 0 <= i; i--) {
			if (charge[i] == null)
				res++;
			else
				break;
		}

		return res;
	}

	/**
	 * @return The number of steps since which the charge began.
	 */
	public int getStepsDone() {
		return CHARGE_LENGTH - getRemainingSteps();
	}

	public void stopCharge() {
		for (int i = 0; i < charge.length; i++) {
			if (charge[i] != null) {
				charge[i] = null;
			} else
				/* No need to go further */
				break;
		}
	}
}
