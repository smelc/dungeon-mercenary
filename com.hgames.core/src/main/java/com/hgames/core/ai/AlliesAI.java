package com.hgames.core.ai;

import java.util.Collections;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.scheduling.MonsterTurnEvent;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.Coord;

/**
 * The AI of monsters whose {@link Team} is {@link Team#PLAYER_ALLIES}.
 * 
 * @author smelC
 * @see MonstersAI
 */
public final class AlliesAI<T> extends AIForAll<T> {

	private static final Boolean DEBUG = Boolean.FALSE;

	public AlliesAI(MonsterTurnEvent<T> mte) {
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
		PCELL.clear();
		/* Consider the target of players */
		for (int i = 0; i < nbp; i++) {
			final IAnimate player = players.get(i);
			final AI pai = player.getAI();
			switch (pai.getState()) {
			case HUNTING:
				final IAnimate hunted = pai.getHunted();
				if (hunted != null && !isInvalidHuntingTarget(hunted)) {
					final double prio = huntingPriority(hunted, true);
					if (0 <= prio && 0 <= 16)
						PCELL.union(hunted, prio);
				}
				continue;
			case GUARDING:
			case SLEEPING:
			case WANDERING:
				continue;
			}
			throw Exceptions.newUnmatchedISE(pai.getState());
		}

		final IAnimate result = PCELL.get();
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

		final Level<?> level = animate.getLevel();
		if (level == null)
			/* Cannot do */
			return;

		switch (ai.getState()) {
		case GUARDING:
			/* Allies never guard, hence fallbacking */
		case HUNTING: {
			final HuntResult hr = hunt(true);
			switch (hr) {
			case FRUSTRATED:
				if (tooMuchFrustrated())
					wander();
				return;
			case HUNTED:
			case WANDERED:
				/* Something was done already */
				return;
			}
			throw Exceptions.newUnmatchedISE(hr);
		}
		case WANDERING: {
			final HuntResult hr = hunt(false);
			switch (hr) {
			case FRUSTRATED:
				wander();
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
	protected void wander() {
		animate.getAI().setWandering(null);
		final AI ai = animate.getAI();
		assert ai.getState() == AIState.WANDERING;
		List<Coord> path = ai.getPath();
		if (path != null && !path.isEmpty()) {
			/* Continue wandering */
			final boolean peakFrustration = Wandering.tryWander(this, false);
			if (DEBUG) {
				Global.infoLog(Tags.AI, animate.toString() + " tried to wander"
						+ (peakFrustration ? " (and its frustration is peaking)" : ""));
			}
			if (peakFrustration) {
				path = pathToGetCloseToPlayer();
				if (path != null && !path.isEmpty()) {
					if (DEBUG)
						Global.infoLog(Tags.AI, "but a new path: " + path + " was obtained");
					ai.setPath(path);
					Wandering.tryWander(this, false);
				} else {
					if (DEBUG)
						Global.infoLog(Tags.AI, "and nothing could be done about it");
				}
			}
		} else {
			/* Get new path */
			path = pathToGetCloseToPlayer();
			if (path == null || path.isEmpty()) {
				if (DEBUG)
					Global.infoLog(Tags.AI, animate.toString() + " could not obtain a new path");
				/* Cannot do */
			} else {
				ai.setPath(path);
				if (DEBUG)
					Global.infoLog(Tags.AI, animate.toString() + " obtained a new path and is about to wander");
				Wandering.tryWander(this, false);
			}
		}
	}

	/**
	 * @return The path to get close to a player, or null if there was a problem.
	 */
	private /* @Nullable */ List<Coord> pathToGetCloseToPlayer() {
		final Level<?> level = animate.getLevel();
		if (level == null)
			return null;
		Level<?> plevel = null;
		final Coord me = animate.toCoord();
		PCELL.clear();
		{
			final List<IAnimate> players = game.getPlayerService().getPlayers(false);
			final int nbp = players.size();
			for (int i = 0; i < nbp; i++) {
				final IAnimate player = players.get(i);
				if (!player.isDead()) {
					if (plevel == null)
						plevel = player.getLevel();
					if (plevel != null && plevel != level)
						return pathToGetToStairToGetTo(plevel);
					final double distance = me.distance(player.toCoord());
					PCELL.union(player, distance);
				}
			}
		}
		final IAnimate chosen = PCELL.get();
		if (chosen == null || chosen.isDead())
			return null;
		final Coord dest = chosen.toCoord();
		if (me.isAdjacent(dest))
			/* No need to move */
			return Collections.emptyList();
		final List<Coord> path = findPathLarge(level, dest, -1, null);
		if (path == null || path.isEmpty())
			return null;
		return path;
	}

	/**
	 * @param target
	 *            Where {@link #getAnimate()} should go.
	 * @return null if there's a problem, otherwise a path.
	 */
	private /* @Nullable */ List<Coord> pathToGetToStairToGetTo(Level<?> target) {
		final Level<?> level = animate.getLevel();
		if (level == null)
			return null;
		final boolean down = level.depth < target.depth;
		final Coord whereToGo = down ? level.exit : level.start;
		if (whereToGo == null)
			/* Should not happen */
			return null;
		final List<Coord> pathToStair = findPathToStair(level, whereToGo);
		if (DEBUG) {
			if (pathToStair != null && !pathToStair.isEmpty())
				Global.infoLog(Tags.AI, animate + " obtained a path to the stair: " + pathToStair);
			else
				Global.infoLog(Tags.AI, animate + " could not find a path to the stair");
		}
		return pathToStair;
	}
}
