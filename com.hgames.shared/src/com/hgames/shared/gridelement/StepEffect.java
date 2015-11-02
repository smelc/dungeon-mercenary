package com.hgames.shared.gridelement;

import squidpony.squidgrid.Direction;

import com.hgames.shared.grid.Grid;
import com.hgames.shared.player.PlayerAIState;

/**
 * What happens when someone steps on a cell.
 * 
 * @author Clément Hurlin
 */
public class StepEffect {

	protected final Grid grid;

	public StepEffect(Grid grid) {
		this.grid = grid;
	}

	/**
	 * Callback done right before {@code ae} moves to {@code d}.
	 * 
	 * @param ae
	 * @param d
	 *            A valid move for {@code ae}.
	 */
	public void preMove(IAnimateElement ae, Direction d) {
		/* Nothing done */
	}

	/**
	 * Callback done right after {@code ae} move. The move has been resolved.
	 * 
	 * @param ae
	 * @param d
	 * 			The move's direction.
	 */
	public void postMove(IAnimateElement ae, Direction d) {
		/* Count stepping on grass, if any */

		final int x = ae.getX();
		final int y = ae.getY();

		final IStackedGridElements sge = grid.getMap()[x][y];
		/* Holds, because an element cannot step on a wall */
		assert !sge.isWall();
		final IStackedGridElements.Stackable stack = (IStackedGridElements.Stackable) sge;

		stack.stepedOn();

		if (ae.isPlayer()) {
			final PlayerAIState pas = (PlayerAIState) ae.getAIState();
			pas.recordMove(d);
		}
	}

}
