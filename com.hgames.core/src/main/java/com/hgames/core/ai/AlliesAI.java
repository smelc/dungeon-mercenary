package com.hgames.core.ai;

import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.pool.HPool;
import com.hgames.core.scheduling.MonsterTurnEvent;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.lib.choice.DoublePriorityCell;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;

/**
 * The AI of monsters whose {@link Team} is {@link Team#PLAYER_ALLIES}.
 * 
 * @author smelC
 * @see MonstersAI
 */
public final class AlliesAI<I extends ILevelIdentifier, T> extends AIForAll<I, T> {

	public AlliesAI(MonsterTurnEvent<I, T> mte) {
		super(mte.getAnimate(), mte.getGame());
	}

	/**
	 * @param level
	 * @return An {@link IAnimate} who is valid w.r.t
	 *         {@link #isInvalidHuntingTarget(com.hgames.rhogue.animate.IAnimate)} .
	 */
	@Override
	public /* @Nullable */ IAnimate chooseHuntingTarget() {
		final List<IAnimate> players = game.getPlayerService().getPlayers(true);
		final int nbp = players.size();
		final HPool pool = game.getGlobal().getPool();
		final DoublePriorityCell<IAnimate> pcell = pool.obtainDPCA();
		assert pcell.get() == null;
		final IAnimate result;
		try {
			/* Consider the target of players */
			for (int i = 0; i < nbp; i++) {
				final IAnimate player = players.get(i);
				assert player.isPlayer();
				final AI pai = player.getAI();
				switch (pai.getState()) {
				case HUNTING_TO_ANOTHER_LEVEL:
					assert false;
					//$FALL-THROUGH$
				case HUNTING:
					final IAnimate hunted = pai.getHunted();
					if (hunted != null && !isInvalidHuntingTarget(hunted)) {
						final double prio = huntingPriority(hunted, true);
						if (0 <= prio && 0 <= 16)
							pcell.union(hunted, prio);
					}
					continue;
				case GUARDING:
				case PRAYING:
				case SLEEPING:
				case WANDERING_TO_ANOTHER_LEVEL:
					assert false;
					//$FALL-THROUGH$
				case WANDERING:
					continue;
				}
				throw Exceptions.newUnmatchedISE(pai.getState());
			}
			result = pcell.get();
		} finally {
			pool.freeDPCA(pcell);
		}
		assert result == null || !isInvalidHuntingTarget(result);
		return result == null ? super.chooseHuntingTarget() : result;
	}

	@Override
	protected void run0() {
		switch (animate.getTeam()) {
		case MONSTERS:
		case NEUTRAL:
		case PLAYER:
			Global.errLog(Tags.AI, "Expecting a " + Team.PLAYER_ALLIES + " animate. Received: " + animate.getTeam());
			return;
		case PLAYER_ALLIES:
			break;
		}

		final AI ai = animate.getAI();
		if (ai == null) {
			Global.errLog(Tags.AI,
					"Seeing a null " + AI.class.getSimpleName() + " in " + AlliesAI.class.getSimpleName() + "::run");
			return;
		}

		if (!Animates.canMove(animate)) {
			/* Should have been handled in MonsterTurnEvent */
			assert false;
			return;
		}

		final Level<?, ?> level = animate.getLevel();
		if (level == null)
			/* Cannot do */
			return;

		switch (ai.getState()) {
		case GUARDING:
		case PRAYING:
			/* Allies never guard/pray, hence fallbacking */
		case HUNTING:
		case HUNTING_TO_ANOTHER_LEVEL: {
			final HuntResult hr = hunt(true);
			switch (hr) {
			case FRUSTRATED:
				if (tooMuchFrustrated())
					defaultAction();
				return;
			case HUNTED:
			case WANDERED:
				/* Something was done already */
				return;
			}
			throw Exceptions.newUnmatchedISE(hr);
		}
		case WANDERING:
		case WANDERING_TO_ANOTHER_LEVEL: {
			final HuntResult hr = hunt(false);
			switch (hr) {
			case FRUSTRATED:
				defaultAction();
				return;
			case HUNTED:
			case WANDERED:
				/* Something was done already */
				return;
			}
			throw Exceptions.newUnmatchedISE(hr);
		}
		case SLEEPING:
			// TODO CH Wake up if player is nearby
			/* Easy */
			return;
		}
		throw Utils.newUnmatchedISE(ai.getState());
	}

	@Override
	protected double huntingPriority(IAnimate enemy, boolean isTargetOfPlayer) {
		final double base = super.huntingPriority(enemy, isTargetOfPlayer);
		/* Bias towards the target of players */
		return base < 0 ? /* invalid */ base : Math.max(0, base - (isTargetOfPlayer ? 3 : 0));
	}

	@Override
	protected void defaultAction() {
		animate.getAI().setWandering(null);
		final AI ai = animate.getAI();
		assert ai.getState() == AIState.WANDERING;
		List<Coord> path = ai.getPath();
		if (path != null) {
			/* Continue wandering */
			final boolean peakFrustration = Wandering.tryWander(this, false);
			if (!peakFrustration)
				/* Frustration did not peak, no need to do something else */
				return;
		}
		/* Get new path */
		final boolean shouldWander = Boolean.TRUE.equals(prepareStateToGetCloseToPlayer());
		if (shouldWander)
			Wandering.tryWander(this, false);
	}

	/**
	 * This method may change the AI's state!
	 * 
	 * @return Whether a path could be set in {@link #animate}'s AI, i.e. whether
	 *         this call was a success. null if no path was set, but we're good
	 *         anyway.
	 */
	@SuppressWarnings("unchecked")
	private Boolean prepareStateToGetCloseToPlayer() {
		final Level<?, ?> level = animate.getLevel();
		if (level == null)
			return Boolean.FALSE;
		Level<I, ?> plevel = null;
		final Coord me = animate.toCoord();
		final HPool pool = game.getGlobal().getPool();
		final IAnimate chosen;
		final DoublePriorityCell<IAnimate> pcell = pool.obtainDPCA();
		try {
			assert pcell.get() == null;
			{
				final List<IAnimate> players = game.getPlayerService().getPlayers(false);
				final int nbp = players.size();
				for (int i = 0; i < nbp; i++) {
					final IAnimate player = players.get(i);
					if (!player.isDead()) {
						if (plevel == null)
							plevel = (Level<I, ?>) player.getLevel();
						if (plevel != null && plevel != level) {
							final List<Coord> path = pathToGoToLevel(plevel);
							if (path == null)
								return Boolean.FALSE;
							else {
								final AI ai = animate.getAI();
								ai.setWanderingToAnotherLevel(path, player);
								return Boolean.TRUE;
							}
						}
						final double distance = me.distance(player.toCoord());
						pcell.union(player, distance);
					}
				}
			}
			chosen = pcell.get();
		} finally {
			pool.freeDPCA(pcell);
		}
		if (chosen == null || chosen.isDead())
			return Boolean.FALSE;
		final Coord dest = chosen.toCoord();
		if (me.isAdjacent(dest))
			/* No need to move */
			return null;
		final List<Coord> path = findPathLarge(level, dest, -1, null);
		if (path == null)
			return Boolean.FALSE;
		final AI ai = animate.getAI();
		ai.setWandering(path);
		return Boolean.TRUE;
	}

}
