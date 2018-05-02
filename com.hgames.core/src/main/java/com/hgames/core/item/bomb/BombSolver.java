package com.hgames.core.item.bomb;

import java.util.Set;

import com.hgames.core.PathChoosingSolver;
import com.hgames.core.Utils;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.item.ThrowableItemSolver;
import com.hgames.core.item.bomb.Bomb.BombActionKind;
import com.hgames.core.level.Level;
import com.hgames.core.level.LightLevelPlacement;
import com.hgames.core.level.LightLevelPlacement.PlacementResult;
import com.hgames.core.messages.IMessages;
import com.hgames.core.scheduling.BombOrBarrelEvent;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 * 
 * @param <U>
 *            The type of color
 */
public abstract class BombSolver<I extends ILevelIdentifier, U> extends ThrowableItemSolver<I, U, Bomb> {

	protected final IAnimate planter;
	protected final BombActionKind bak;

	/**
	 * A fresh solver.
	 * 
	 * @param game
	 * @param item
	 * @param bak
	 */
	public BombSolver(Game<I, U> game, IAnimate planter, Bomb item, BombActionKind bak,
			boolean shouldSuggestPanelShortcut) {
		super(game, planter, item, shouldSuggestPanelShortcut);
		this.planter = planter;
		this.bak = bak;
	}

	@Override
	public void solve() {
		switch (bak) {
		case ACTIVATE:
			final Coord where = ae.toCoord();
			final Level<?> dst = planter.getLevel();
			final LightLevelPlacement placement = new LightLevelPlacement(game, dst);
			final Bomb clone = (Bomb) toPutOnFloorWhenDropping();
			final PlacementResult canDropAt = canDropAt(placement, where, clone, false, true);
			switch (canDropAt) {
			case FALLEN:
				// Should not happen because we disallowed falling in call to canDropAt
				assert false;
				//$FALL-THROUGH$
			case NOT_PLACED:
				/*
				 * Cannot drop where the player stands, hence not dropping. We don't want to
				 * drop some undefined place around him (as we do for classical dropping).
				 */
				game.getMessageService().write(game.getMessages().cannotDrop(item, true));
				return;
			case PLACED:
				/* We're doing it! */
				clone.activate(where, false);
				@SuppressWarnings("unchecked")
				final Level<U> level = (Level<U>) planter.getLevel();
				game.getScheduler().schedule(new BombOrBarrelEvent<I, U>(game, level, clone));
				/* To turn off possible suggestion of 'drop' shortcut */
				shouldSuggestPanelShortcut = false;
				/* Will reuse 'clone' */
				super.drop();
				return;
			}
			throw Exceptions.newUnmatchedISE(canDropAt);
		case THROW:
			game.togglePathChoosingMode(this);
			return;
		case DROP:
			super.drop();
			return;
		}
		throw Utils.newUnmatchedISE(bak);
	}

	@Override
	public final boolean rayIsOnlyStoppedByWalls() {
		/* Thrown potions are stopped by usual things (animates, barrels) */
		return false;
	}

	@Override
	public final Direction[] getAffectedDirections() {
		return Direction.OUTWARDS;
	}

	@Override
	public final Set<Coord> getAffectedArea(Coord impactPoint) {
		return null;
	}

	@Override
	public boolean mayAffect(IMapCell mc, Coord c) {
		return BombOrBarrelEvent.mayAffect(item, mc);
	}

	@Override
	public String getCancelMessage(IMessages msgs) {
		return msgs.cancelThrow();
	}

	@Override
	public boolean requiresConfirmationWhenAppliedAt(IAnimate target) {
		switch (item.getBombKind()) {
		case DYNAMITE:
		case PARALYSIS:
		case POISON:
			/* Because all bombs are negative */
			return target.getTeam().allies(planter.getTeam(), true);
		}
		throw Utils.newUnmatchedISE(item.getBombKind());
	}

	@Override
	public final PathChoosingSolver.ThrowableOrSpellTarget getTargetKind() {
		return PathChoosingSolver.ThrowableOrSpellTarget.ENEMY;
	}

	@Override
	public PathChoosingSolverKind getPathChoosingSolverKind() {
		return PathChoosingSolverKind.BOMB_THROWER;
	}

}
