package com.hgames.core.dm.ai;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.monster.AI;
import com.hgames.core.dm.monster.IGuardable;
import com.hgames.core.dm.monster.AI.AIState;
import com.hgames.core.dm.scheduling.MonsterTurnEvent;
import com.hgames.core.dm.team.Team;
import com.hgames.lib.choice.DoublePriorityCell;
import com.hgames.lib.collection.Union;

import squidpony.squidmath.Coord;

/**
 * The AI of monsters whose {@link Team} is {@link Team#PLAYER_ALLIES}.
 * 
 * @author smelC
 */
public class AlliesAI<T> extends AIForAll<T> {

	private static final DoublePriorityCell<IAnimate> PCELL = DoublePriorityCell.createEmpty();

	public AlliesAI(MonsterTurnEvent<T> mte) {
		super(mte.getMonster(), mte.getGame());
	}

	@Override
	public void run() {
		switch (animate.getTeam()) {
		case MONSTERS:
		case NEUTRAL:
		case PLAYER:
			Global.errLog(Tags.AI,
					"Expecting a " + Team.PLAYER_ALLIES + " animate. Received: " + animate.getTeam());
			return;
		case PLAYER_ALLIES:
			break;
		}

		final AI ai = animate.getAI();
		if (ai == null) {
			Global.errLog(Tags.AI, "Seeing a null " + AI.class.getSimpleName() + " in "
					+ AlliesAI.class.getSimpleName() + "::run");
			return;
		}

		final Level<?> level = animate.getLevel();
		if (level == null)
			/* Cannot do */
			return;

		if (animate.getAttributes().isParalyzed())
			/* Easy */
			return;

		switch (ai.getState()) {
		case GUARDING:
			final Coord guarded = ai.getGuarded();
			final IGuardable ig = guarded == null ? null
					: level.grid.map[guarded.x][guarded.y].getGuardable();
			if (ig == null) {
				/* Happens if guarding becomes uninteresting */
				default_();
			} else {
				IAnimate hunted = ai.getHunted();
				if (hunted == null)
					hunted = chooseHuntingTarget(level);
				if (hunted == null) {
					tryGuarding(level);
				} else {
					if (!Guarding.tryHuntingWhenGuarding(this, hunted)) {
						/* Looks like I should guard after all */
						tryGuarding(level);
					}
					/* else I hunted */
				}
			}
			return;
		case HUNTING: {
			default_();
			return;
		}
		case WANDERING:
			final boolean hunted = hunt();
			if (hunted)
				return;
			/* XXX CH I should try to guard */
			List<Coord> path = ai.getPath();
			if (path != null && !path.isEmpty()) {
				/* Continue wandering */
				Wandering.tryWander(this, level, false);
				/* There's nothing we can do if it failed */
				return;
			} else {
				/* Get new path */
				path = pathToGetCloseToPlayer();
				if (path == null)
					/* Cannot do */
					return;
				else if (!path.isEmpty()) {
					ai.setPath(path);
					Wandering.tryWander(this, level, false);
				} else {
					assert path.isEmpty();
					/* Nothing to do */
				}
				return;
			}
		case SLEEPING:
			// TODO CH Wake up if player is nearby
			/* Easy */
			return;
		}
		throw Utils.newUnmatchedISE(ai.getState());
	}

	protected void default_() {
		final boolean hunted = hunt();
		if (!hunted) {
			final AI ai = animate.getAI();
			/* State changed or frustration is too high */
			if (ai.getState() != AIState.HUNTING || ai.tooMuchFrustrated(true))
				tryGetCloseToPlayer();
			else
				ai.incFrustation(true);
		}
	}

	protected void tryGuarding(Level<?> level) {
		final boolean tooMuchFrustrated = Guarding.tryGuarding(this, animate.getAI());
		if (tooMuchFrustrated)
			tryGetCloseToPlayer();
	}

	/**
	 * @return Whether hunting succeeded.
	 */
	protected boolean hunt() {
		final Level<?> level = animate.getLevel();
		if (level == null)
			return false;
		final AI ai = animate.getAI();
		/* @Nullable */ IAnimate hunted = ai.getHunted();
		final boolean changeState;
		if (hunted == null || hunted.isDead() || !hunted.getTeam().adversaries(animate.getTeam())) {
			/* No target, or target needs updating */
			hunted = chooseHuntingTarget(level);
			changeState = true;
		} else {
			if (isInvalidHuntingTarget(hunted)) {
				hunted = chooseHuntingTarget(level);
				if (hunted == null) {
					/* Cannot do */
					/* Forget target */
					ai.setHunting(null, false);
					return false;
				}
			}
			changeState = false;
		}
		if (hunted == null)
			return false;
		if (changeState)
			ai.setHunting(hunted, true);
		final boolean frustrated = Hunting.huntTarget(this, ai, false);
		if (frustrated)
			ai.incFrustation(true);
		return frustrated;
	}

	private /* @Nullable */ IAnimate chooseHuntingTarget(Level<?> level) {
		final Team myTeam = animate.getTeam();
		final List<IAnimate> players = game.getPlayers(true);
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
			throw Utils.newUnmatchedISE(pai.getState());
		}

		/* Usual algorithm for targets */
		final Union<Coord> myEnemies = level.getEnemiesOf(myTeam);
		int roll = -1;
		final Iterator<Coord> it = myEnemies.iterator();
		while (it.hasNext() && roll < 32) {
			roll++;
			final Coord c = it.next();
			final IAnimate candidate = level.extras.getWalkerAt(c);
			if (candidate == null) {
				Global.errLog(Tags.AI, "Expected to find an enemy of " + animate + " at " + c
						+ ", but there's no one there. A cache is wrong.");
				continue;
			}
			final double prio = huntingPriority(candidate, false);
			if (0 <= prio && prio <= 12)
				PCELL.union(candidate, prio);
		}

		return PCELL.get();
	}

	/** Whether the trial was successful */
	private boolean tryGetCloseToPlayer() {
		final List<Coord> path = pathToGetCloseToPlayer();
		if (path == null)
			return false;
		if (!path.isEmpty()) {
			final AI ai = animate.getAI();
			ai.setWandering(path);
		}
		return true;
	}

	/**
	 * @return The path to get close to a player, or null if there was a
	 *         problem.
	 */
	private /* @Nullable */ List<Coord> pathToGetCloseToPlayer() {
		final Level<?> level = animate.getLevel();
		if (level == null)
			return null;
		Level<?> plevel = null;
		final Coord me = animate.toCoord();
		PCELL.clear();
		{
			final List<IAnimate> players = game.getPlayers(false);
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
	private List<Coord> pathToGetToStairToGetTo(Level<?> target) {
		final Level<?> level = animate.getLevel();
		if (level == null)
			return null;
		final boolean down = level.depth < target.depth;
		final Coord whereToGo = down ? level.exit : level.start;
		if (whereToGo == null)
			/* Should not happen */
			return null;
		return findPathToStair(level, whereToGo);
	}

	/**
	 * @param enemy
	 *            The candidate enemy
	 * @param isTargetOfPlayer
	 *            Whether {@code enemy} is targeted by a player.
	 * @return The priority of hunting enemy. The smaller the better, but >= 0.
	 *         Or -1 if should be ruled out.
	 */
	private double huntingPriority(IAnimate enemy, boolean isTargetOfPlayer) {
		final double result = animate.toCoord().distance(enemy.toCoord());
		if (animate.getRace().getSightDistance() < result)
			/* Too far */
			return -1;
		if (!hasLOS(enemy, enemy))
			return -1;
		return Math.max(0, result - (isTargetOfPlayer ? 3 : 0));
	}
}
