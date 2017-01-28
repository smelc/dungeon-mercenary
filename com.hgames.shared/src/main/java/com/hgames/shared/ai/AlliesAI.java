package com.hgames.shared.ai;

import java.util.Iterator;
import java.util.List;

import com.hgames.lib.choice.DoublePriorityCell;
import com.hgames.lib.collection.Union;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.level.Level;
import com.hgames.shared.monster.AI;
import com.hgames.shared.monster.IGuardable;
import com.hgames.shared.pool.HPool;
import com.hgames.shared.scheduling.MonsterTurnEvent;
import com.hgames.shared.team.Team;

import squidpony.squidmath.Coord;

/**
 * The AI of monsters whose {@link Team} is {@link Team#PLAYER_ALLIES}.
 * 
 * @author smelC
 */
public class AlliesAI<T> extends AIForAll<T> {

	private static final DoublePriorityCell<IAnimate> PCELL = DoublePriorityCell.createEmpty();

	private final static boolean DEBUG = true;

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

		switch (ai.getState()) {
		case GUARDING:
			final Coord guarded = ai.getGuarded();
			final IGuardable ig = guarded == null ? null
					: level.grid.map[guarded.x][guarded.y].getGuardable();
			if (ig == null) {
				/* Happens if guarding becomes uninteresting */
				default_(level);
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
			final boolean tooMuchFrustrated = tryHunting(level);
			if (tooMuchFrustrated) {
				ai.resetFrustration(true);
				tryGetCloseToPlayer(level);
			}
			return;
		}
		case WANDERING:
			final boolean tooMuchFrustrated = Wandering.tryWander(this, level, false);
			if (tooMuchFrustrated) {
				ai.resetFrustration(false);
				default_(level);
			} else {
				if (DEBUG)
					Global.infoLog(Tags.AI, "Ally " + animate + " could wander");
			}

			return;
		case SLEEPING:
			/* Easy */
			return;
		}
		throw Utils.newUnmatchedISE(ai.getState());
	}

	protected void default_(Level<?> level) {
		final boolean hunted = tryHunting(level);
		if (!hunted)
			tryGetCloseToPlayer(level);
	}

	protected void tryGuarding(Level<?> level) {
		final boolean tooMuchFrustrated = Guarding.tryGuarding(this, animate.getAI());
		if (tooMuchFrustrated)
			tryGetCloseToPlayer(level);
	}

	/**
	 * @return Whether hunting succeeded.
	 */
	protected boolean tryHunting(Level<?> level) {
		final AI ai = animate.getAI();
		/* @Nullable */ IAnimate hunted = ai.getHunted();
		if (hunted == null)
			hunted = chooseHuntingTarget(level);
		if (hunted == null)
			return false;
		ai.setHunting(hunted, true);
		final boolean frustrated = Hunting.huntTarget(this, ai, false);
		if (frustrated)
			ai.incFrustation(true);
		return frustrated;
	}

	private /* @Nullable */ IAnimate chooseHuntingTarget(Level<?> level) {
		final Team myTeam = animate.getTeam();
		final HPool pool = game.getGlobal().pool;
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
				if (hunted != null && hunted.getTeam().adversaries(myTeam)) {
					final double prio = huntingPriority(hunted, true);
					if (0 <= prio)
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
		final Union<Coord> myEnemies = level.getEnemiesOf(pool, myTeam);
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
			if (0 <= prio)
				PCELL.union(candidate, prio);
		}

		return PCELL.get();
	}

	/** Whether the trial was successful */
	private boolean tryGetCloseToPlayer(Level<?> level) {
		final Coord me = animate.toCoord();
		PCELL.clear();
		{
			final List<IAnimate> players = game.getPlayers(false);
			final int nbp = players.size();
			for (int i = 0; i < nbp; i++) {
				final IAnimate player = players.get(i);
				if (!player.isDead()) {
					final double distance = me.distance(player.toCoord());
					PCELL.union(player, distance);
				}
			}
		}
		final IAnimate chosen = PCELL.get();
		if (chosen == null || chosen.isDead())
			return false;
		final Coord dest = chosen.toCoord();
		if (me.isAdjacent(dest))
			/* No need to move */
			return true;
		final List<Coord> path = findPathLarge(level, dest, -1, null);
		if (path == null || path.isEmpty())
			return false;
		final AI ai = animate.getAI();
		ai.setWandering(path);
		return true;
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
		return Math.max(0, result - (isTargetOfPlayer ? 3 : 0));
	}
}
