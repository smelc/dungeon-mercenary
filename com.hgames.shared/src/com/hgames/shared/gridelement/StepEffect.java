package com.hgames.shared.gridelement;

import java.io.Serializable;

import com.hgames.shared.IGame;
import com.hgames.shared.Utils;
import com.hgames.shared.grid.Grid;
import com.hgames.shared.gridelement.LiquidOrPlant.Kind;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.player.PlayerAIState;

import squidpony.squidmath.Coord;

/**
 * What happens when someone steps on a cell.
 * 
 * @author smelC
 */
public class StepEffect implements Serializable {

	protected final Grid grid;

	protected boolean onWaterBefore;
	protected boolean onShallowWaterBefore;

	private static final long serialVersionUID = 2004741343557672601L;

	public StepEffect(Grid grid) {
		this.grid = grid;
	}

	/**
	 * Callback done right before {@code ae} moves to {@code cdest}.
	 * 
	 * @param game
	 * @param ae
	 * @param cdest
	 *            A valid move for {@code ae}.
	 */
	public void preMove(IGame<?> game, IAnimateElement ae, Coord cdest) {
		final IStackedGridElements[][] map = grid.getMap();
		final IStackedGridElements sge = map[cdest.x][cdest.y];
		/* Holds, because an element cannot be on a wall */
		assert !sge.isWall();

		final IStackedGridElements.Stackable stack = (IStackedGridElements.Stackable) sge;
		{
			final Coord cnow = ae.toCoord();
			final IStackedGridElements.Stackable now = (IStackedGridElements.Stackable) map[cnow.x][cnow.y];
			final LiquidOrPlant nlop = now.getLiquidOrPlant();
			onShallowWaterBefore = nlop != null && nlop.kind == Kind.SHALLOW_WATER;
			onWaterBefore = nlop != null && nlop.kind == Kind.WATER;
		}

		final LiquidOrPlant lop = stack.getLiquidOrPlant();

		if (!ae.isPlayer() || lop == null)
			return;

		switch (lop.kind) {
		case GRASS:
			if (1 < game.getCurrentLevel().getDepth())
				/* Not a noob: don't spam */
				return;
			final int i = lop.i;
			final IMessages msgs = game.getGlobal().messages;

			final int level;
			if (i == 0)
				level = 0;
			else if (1 <= i && i <= 3)
				level = 1;
			else if (4 <= i && i <= 6)
				level = 2;
			else if (7 <= i && i <= 9)
				level = 3;
			else
				level = -1;
			if (0 == level)
				game.writeInInfoPanel(msgs.youStepOnGrass(), null);
			else if (0 < level)
				game.writeInInfoPanel(msgs.someoneSteppedOnGrass(level - 1), null);
			return;
		case LAVA:
			return;
		case MUD:
		case SHALLOW_WATER:
		case WATER:
			return;
		}
		throw Utils.newUnmatchedISE(lop.kind);
	}

	/**
	 * Callback done right after {@code ae} move.
	 * 
	 * @param game
	 * @param ae
	 * @param cdest
	 *            The move's destination.
	 */
	public void postMove(IGame<?> game, IAnimateElement ae, Coord cdest) {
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

			final LiquidOrPlant lop = stack.getLiquidOrPlant();

			if (!onShallowWaterBefore && lop != null && lop.kind == Kind.SHALLOW_WATER)
				/* Not on shallow water before and on shallow water now */
				game.writeInInfoPanel(game.getGlobal().messages.youreInWaterUntilTheKnees(), null);
		}
	}

}
