package com.hgames.shared.gridelement;

import java.io.Serializable;

import com.hgames.shared.grid.Grid;
import com.hgames.shared.player.PlayerAIState;

import squidpony.squidmath.Coord;

/**
 * What happens when someone steps on a cell.
 * 
 * @author Clément Hurlin
 */
public class StepEffect implements Serializable {

	protected final Grid grid;

	private static final long serialVersionUID = 2004741343557672601L;

	public StepEffect(Grid grid) {
		this.grid = grid;
	}

	/**
	 * Callback done right before {@code ae} moves to {@code cdest}.
	 * 
	 * @param ae
	 * @param cdest
	 *            A valid move for {@code ae}.
	 */
	public void preMove(IAnimateElement ae, Coord cdest) {
		/* Nothing done */
	}

	/**
	 * Callback done right after {@code ae} move.
	 * 
	 * @param ae
	 * @param cdest
	 *            The move's destination.
	 */
	public void postMove(IAnimateElement ae, Coord cdest) {
		/* Count stepping on grass, if any */

		final IStackedGridElements sge = grid.getMap()[cdest.x][cdest.y];
		/* Holds, because an element cannot step on a wall */
		assert !sge.isWall();
		final IStackedGridElements.Stackable stack = (IStackedGridElements.Stackable) sge;

		stack.stepedOn();

		if (ae.isPlayer()) {
			final PlayerAIState pas = (PlayerAIState) ae.getAIState();
			final Coord aec = ae.toCoord();
			if (aec.isAdjacent(cdest)) {
				pas.recordMove(aec.toGoTo(cdest));
			} else
				pas.stopCharge();
		}
	}

}
