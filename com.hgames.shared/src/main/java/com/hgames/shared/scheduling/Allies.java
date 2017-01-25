package com.hgames.shared.scheduling;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.level.Level;
import com.hgames.shared.monster.AI;
import com.hgames.shared.monster.IGuardable;
import com.hgames.shared.pool.HPool;
import com.hgames.shared.scheduling.MonsterTurnEvent.TargetAndDistance;
import com.hgames.shared.team.Team;

import squidpony.squidmath.Coord;

/**
 * The AI of monsters whose {@link Team} is {@link Team#PLAYER_ALLIES}.
 * 
 * @author smelC
 */
public class Allies {

	/** Do not access directly, use {@link Hunting#getTadQueue()} */
	static private PriorityQueue<TargetAndDistance> tadQueue;

	static <T> void run(MonsterTurnEvent<T> mte) {
		final IAnimate animate = mte.getMonster();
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
					+ Allies.class.getSimpleName() + "::run");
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
				default_(mte, level);
			} else {
				IAnimate hunted = ai.getHunted();
				if (hunted == null)
					hunted = chooseFreshHuntingTarget(mte, level);
				if (hunted == null) {
					tryGuarding(mte, level, ai);
				} else {
					if (!Guarding.tryHuntingWhenGuarding(mte, hunted)) {
						/* Looks like I should guard after all */
						tryGuarding(mte, level, ai);
					}
					/* else I hunted */
				}
			}
			return;
		case HUNTING: {
			final boolean tooMuchFrustrated = tryHunting(mte, level);
			if (tooMuchFrustrated) {
				ai.resetFrustration(true);
				default_(mte, level);
			}
			return;
		}
		case WANDERING:
			final boolean tooMuchFrustrated = Wandering.tryWander(mte, level, false);
			if (tooMuchFrustrated) {
				ai.resetFrustration(false);
				default_(mte, level);
			}
			return;
		case SLEEPING:
			/* Easy */
			return;
		}
		throw Utils.newUnmatchedISE(ai.getState());
	}

	private static <T> void default_(MonsterTurnEvent<T> mte, Level<?> level) {
		final boolean hunted = tryHunting(mte, level);
		if (hunted)
			return;
		tryGetCloseToPlayer(mte, level);
	}

	private static <T> void tryGuarding(MonsterTurnEvent<T> mte, Level<?> level, AI ai) {
		final boolean tooMuchFrustrated = Guarding.tryGuarding(mte, ai);
		if (tooMuchFrustrated)
			tryGetCloseToPlayer(mte, level);
	}

	/**
	 * @return Whether hunting succeeded.
	 */
	private static <T> boolean tryHunting(MonsterTurnEvent<T> mte, Level<?> level) {
		final IAnimate me = mte.getMonster();
		final AI ai = me.getAI();
		/* @Nullable */ IAnimate hunted = ai.getHunted();
		if (hunted == null)
			hunted = chooseHuntingTarget(mte, level);
		if (hunted == null)
			return false;
		return true;
	}

	private static <T> /* @Nullable */ IAnimate chooseHuntingTarget(MonsterTurnEvent<T> mte, Level<?> level) {
		final IAnimate me = mte.getMonster();
		final Team myTeam = me.getTeam();
		final HPool pool = mte.game.getGlobal().pool;
		final ArrayList<IAnimate> candidates = pool.obtainALA();
		try {
			/* Consider the target of players */
			final List<IAnimate> players = mte.game.getPlayers(true);
			final int nbp = players.size();
			for (int i = 0; i < nbp; i++) {
				final IAnimate player = players.get(i);
				final AI pai = player.getAI();
				switch (pai.getState()) {
				case HUNTING:
					final IAnimate hunted = pai.getHunted();
					if (hunted != null && hunted.getTeam().adversaries(myTeam))
						candidates.add(hunted);
					continue;
				case GUARDING:
				case SLEEPING:
				case WANDERING:
					continue;
				}
				throw Utils.newUnmatchedISE(pai.getState());
			}

			/* Consider targets in sight */

			return null;
		} finally {
			pool.freeALA(candidates);
		}
	}

	/** Whether the trial was successful */
	private static <T> boolean tryGetCloseToPlayer(MonsterTurnEvent<T> mte, Level<?> level) {
		final List<IAnimate> players = mte.game.getPlayers(false);
		final IAnimate ally = mte.getMonster();
		final Coord me = ally.toCoord();
		final int nbp = players.size();
		IAnimate chosen = null;
		if (nbp == 0)
			return false;
		else if (nbp == 1)
			/* Easy */
			chosen = players.get(0);
		else {
			final PriorityQueue<TargetAndDistance> queue = getTadQueue();
			final HPool pool = mte.game.getGlobal().pool;
			try {
				for (int i = 0; i < nbp; i++) {
					final IAnimate player = players.get(i);
					if (!player.isDead()) {
						final TargetAndDistance tnd = pool.obtainTnD();
						tnd.target = player;
						tnd.distance = me.distance(player.toCoord());
						queue.add(tnd);
					}
				}
				if (!queue.isEmpty()) {
					final TargetAndDistance tnd = queue.poll();
					chosen = tnd.target;
					pool.freeTnD(tnd);
				}
			} finally {
				while (!queue.isEmpty())
					pool.freeTnD(queue.poll());
			}
			assert queue.isEmpty();
		}
		if (chosen == null || chosen.isDead())
			return false;
		final Coord dest = chosen.toCoord();
		if (me.isAdjacent(dest))
			/* No need to move */
			return true;
		final List<Coord> path = mte.findPathLarge(level, dest, -1, null);
		if (path == null || path.isEmpty())
			return false;
		final AI ai = ally.getAI();
		ai.setWandering(path);
		return true;
	}

	private static <T> /* @Nullable */ IAnimate chooseFreshHuntingTarget(MonsterTurnEvent<T> mte,
			Level<?> level) {
		// TODO Auto-generated method stub
		return null;
	}

	private static PriorityQueue<TargetAndDistance> getTadQueue() {
		if (tadQueue == null)
			tadQueue = new PriorityQueue<TargetAndDistance>(1, TargetAndDistance.COMP);
		else
			tadQueue.clear();
		return tadQueue;
	}

}
