package com.hgames.shared.ai;

import java.util.ArrayList;
import java.util.List;

import com.hgames.lib.collection.queue.DoublePriorityCell;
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

	public AlliesAI(MonsterTurnEvent<T> mte) {
		super(mte.getMonster(), mte.getGame());
	}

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
					hunted = chooseFreshHuntingTarget(this, level);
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
				default_(level);
			}
			return;
		}
		case WANDERING:
			final boolean tooMuchFrustrated = Wandering.tryWander(this, level, false);
			if (tooMuchFrustrated) {
				ai.resetFrustration(false);
				default_(level);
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
		if (hunted)
			return;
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
		return true;
	}

	private /* @Nullable */ IAnimate chooseHuntingTarget(Level<?> level) {
		final Team myTeam = animate.getTeam();
		final HPool pool = game.getGlobal().pool;
		final ArrayList<IAnimate> candidates = pool.obtainALA();
		try {
			/* Consider the target of players */
			final List<IAnimate> players = game.getPlayers(true);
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

	private /* @Nullable */ IAnimate chooseFreshHuntingTarget(AIForAll<T> mte, Level<?> level) {
		// TODO Auto-generated method stub
		return null;
	}

}
