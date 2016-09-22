package com.hgames.shared.scheduling;

import static com.hgames.shared.level.LevelUtils.hasLOS;
import static com.hgames.shared.level.LevelUtils.neighborTo;
import static com.hgames.shared.level.LevelUtils.onMapCellKind;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

import com.hgames.shared.Global;
import com.hgames.shared.IRace.Intelligence;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.Utils.CoordAndDistance;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.group.IGroup;
import com.hgames.shared.level.Level;
import com.hgames.shared.monster.AI;
import com.hgames.shared.pool.HPool;
import com.hgames.shared.scheduling.MonsterTurnEvent.TargetAndDistance;

import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;

public class Hunting {

	static void startHunting(MonsterTurnEvent<?> mte, Level<?> level, AI mas, IAnimateElement target) {
		mas.setHunting(target, true);
		tryHunting(mte, mas);
	}

	static void tryHunting(MonsterTurnEvent<?> mte, AI mas) {
		final boolean increaseFrustration = tryHunting0(mte, mas, false);
		if (increaseFrustration) {
			mas.incFrustation(false);
			if (mas.tooMuchFrustrated(false))
				mas.setWandering(null);
		} else
			mas.resetFrustration(false);

		final IAnimateElement hunted = mas.getHunted();
		if (hunted != null) {
			final Level<?> mine = mte.monster.getLevel();
			final Level<?> other = hunted.getLevel();
			if (mine == other) {
				if (!mine.grid.calculateLOS(mte.monster, hunted))
					mas.incFrustation(true);
				if (mte.monster.getRace().getIntelligence()
						.getMemory() < (int) Math.floor(mte.monster.toCoord().distance(hunted.toCoord()))) {
					mas.incFrustation(true);
				}
				if (mas.tooMuchFrustrated(true))
					mas.setWandering(null);
			}
		}
		/*
		 * else monster can be en route to the stair. Don't interfere with that.
		 */

	}

	/**
	 * @return Whether frustration must be increased.
	 */
	static boolean tryHunting0(MonsterTurnEvent<?> mte, AI mas, boolean changeStateIfFailing) {
		final Level<?> level = mte.monster.getLevel();
		if (level == null) {
			Global.errLog(Tags.AI, "Unexpecteds state in " + Hunting.class.getSimpleName()
					+ "::tryHunting0: monster has no Level");
			return false;
		}

		final Coord mpos = mte.monster.toCoord();
		final IAnimateElement hunted = mas.getHunted();
		if (hunted == null) {
			/* Should not happen */
			Global.errLog(Tags.AI,
					"Unexpected but harmless state in " + Hunting.class.getSimpleName() + ".tryHunting");
			return true;
		}

		{
			/* Handle that target might have left the level */
			final Level<?> hlevel = hunted.getLevel();
			if (hlevel == null) {
				Global.errLog(Tags.AI, "Unexpecteds state in " + Hunting.class.getSimpleName()
						+ "::tryHunting0: target has no Level");
				return false;
			}
			if (level != hlevel) {
				if (mte.monster.getMonsterKind().isWaterborn())
					/* Waterborn monsters do not take stairs */
					return true;

				final /* @Nullable */ Coord pathEnd = mas.getPathEnd();
				final Coord stairToTake = level.depth < hlevel.depth
						? /* target when down */ level.exit : level.start;
				if (!stairToTake.equals(pathEnd)) {
					/*
					 * Need to compute the route. Not using DijkstraMap, because
					 * stairs aren't walkable.
					 */
					final Coord dest = mte.findClosestWalkableToMoveTo(level, stairToTake, false);
					if (dest == null)
						return true;
					final List<Coord> path = mte.findPathLarge(level, dest,
							(int) Math.ceil(mpos.distance(stairToTake)), null);
					if (path == null || path.isEmpty())
						return true;
					/* Because the stair cannot be walked on */
					assert !path.get(path.size() - 1).equals(stairToTake);
					path.add(stairToTake);
					mas.setPath(path);
				}

				final LinkedList<Coord> road = mas.getPath();
				return road == null || road.isEmpty() ? true : mte.goToOrHit(road.getFirst(), true);
			}
		}

		{
			if (!mte.monster.isFlying() && onMapCellKind(hunted, IMapCell.Kind.CHASM)) {
				final LinkedList<Coord> path = mas.getPath();
				if (path != null && !path.isEmpty() && !neighborTo(mte.monster, IMapCell.Kind.CHASM))
					/* I'm not on the chasm's edge; let's finish my path */
					return mte.goToOrHit(path.get(0), true);
				else {
					/*
					 * Damn, my target is trying to flee from me by going over a
					 * chasm
					 */
					final List<Coord> road = handleFlyingHuntedTargetWhileImNot(mte, hunted);
					if (road != null && !road.isEmpty()) {
						mas.setPath(road);
						return mte.goToOrHit(road.get(0), true);
					} else
						return true;
				}
			}
		}

		final int preferredDistance = mte.monster.getPreferredAttackDistance();

		final List<Coord> path;

		final Coord target = hunted.toCoord();
		if (mpos.isAdjacent(target)) {
			if (preferredDistance <= 1 || mte.monster.isMostlyContactFighter()) {
				/*
				 * Let's hit 'target' or do the last move if blocked by a
				 * diagonal obstacle
				 */
				return mte.goToOrHit(target, false);
			} else {
				/* a ranged attacker close to its target: try to flee */
				path = mte.findFleePath(level, target);
			}
		} else {
			final double distance = mpos.distance(target);
			final boolean mostlyContactFighter = mte.monster.isMostlyContactFighter();
			if ((int) Math.ceil(distance) <= preferredDistance
					&& mte.attackAtDistance(mte.game.getStableRNG(), hunted)) {
				/* At a correct distance and could attack */
				return false;
			} else if (!mostlyContactFighter) {
				/* Too close and not a contact fighter. Let's flee. */
				path = mte.findFleePath(level, target);
			} else {
				/*
				 * Too far or at distance but could not attack and a contact
				 * fighter, let's find an attack path. We do not use a previous
				 * result, since the target can move.
				 */
				path = mte.findAttackPath(level, hunted.toCoord(),
						mostlyContactFighter ? 1 : preferredDistance, null);
			}
		}

		if (path == null || path.isEmpty())
			return true;

		/* Give path's ownership to 'mas' */
		mas.setPath(path);
		return mte.goToOrHit(path.get(0), true);
	}

	static /* @Nullable */IAnimateElement chooseFreshHuntingTarget(MonsterTurnEvent<?> mte, Level<?> level) {
		final IAnimateElement chosen = chooseFreshHuntingTarget0(mte, level);
		if (chosen == null)
			return null;
		else
			return hasLOS(level, mte.monster, chosen.toCoord()) ? chosen : null;
	}

	private static List<Coord> handleFlyingHuntedTargetWhileImNot(MonsterTurnEvent<?> mte,
			IAnimateElement hunted) {
		/*
		 * Let's try to find a walkable cell, that is the closest to the target;
		 * and go there
		 */
		final Coord target = hunted.toCoord();
		final Global global = mte.game.getGlobal();
		final HPool pool = global.pool;
		final ArrayList<Coord> disc = pool.obtainALC();
		final PriorityQueue<CoordAndDistance> queue = pool.obtainPQCAD();
		try {
			DungeonUtility.circle(mte.monster.getX(), mte.monster.getY(), 4, disc);
			final int bound = disc.size();
			for (int i = 0; i < bound; i++) {
				final Coord inDisc = disc.get(i);
				if (!mte.canBeOn(inDisc.x, inDisc.y, true))
					continue;
				final CoordAndDistance cnd = pool.obtainCnD();
				cnd.c = inDisc;
				cnd.distance = inDisc.distance(target);
				queue.add(cnd);
			}
			if (queue.isEmpty())
				return null;
			else {
				final Coord whereToGo;
				{
					final CoordAndDistance cnd = queue.poll();
					whereToGo = cnd.c;
					/* Free first one */
					pool.freeCnD(cnd);
					while (!queue.isEmpty())
						/* Free rest */
						pool.freeCnD(queue.poll());
				}
				if (whereToGo.equals(mte.monster.toCoord()))
					/* Ideal position already */
					return Collections.emptyList();
				else
					return mte.findPathLarge(mte.monster.getLevel(), whereToGo, -1, null);
			}
		} finally {
			pool.freeALC(disc);
			pool.freePQCAD(queue);
		}
	}

	private static /* @Nullable */IAnimateElement chooseFreshHuntingTarget0(MonsterTurnEvent<?> mte,
			Level<?> level) {
		final Coord start = mte.monster.toCoord();
		final IAnimateElement gtarget = getHuntingTarget(mte.monster.getGroup());
		if (gtarget != null)
			/* Take target from group */
			return gtarget;
		final boolean iFly = mte.monster.isFlying();
		final Intelligence intel = mte.monster.getRace().getIntelligence();
		final List<IAnimateElement> players = mte.game.getPlayers(true);
		switch (intel) {
		case DUMB: {
			if (players.isEmpty())
				return null;
			final IAnimateElement target = mte.game.getGlobal().detailRNG.getRandomElement(players);
			if (!iFly && onMapCellKind(target, IMapCell.Kind.CHASM))
				/* Do not start hunting a flying target, as I don't fly */
				return null;
			else
				return target;
		}
		case NORMAL:
		case SMART: {
			final PriorityQueue<TargetAndDistance> queue = new PriorityQueue<TargetAndDistance>(1,
					TargetAndDistance.COMP);
			final int nbp = players.size();
			for (int i = 0; i < nbp; i++) {
				final IAnimateElement player = players.get(i);
				if (!iFly && onMapCellKind(player, IMapCell.Kind.CHASM))
					/* Do not start hunting a flying target, as I don't fly */
					continue;
				queue.add(new TargetAndDistance(player, start.distance(player.toCoord())));
			}
			final TargetAndDistance td = queue.isEmpty() ? null : queue.poll();
			return td == null ? null : td.target;
		}
		}
		throw Utils.newUnmatchedISE(intel);
	}

	private static /* @Nullable */ IAnimateElement getHuntingTarget(/* @Nullable */ IGroup g) {
		if (g == null)
			return null;
		final Set<IAnimateElement> members = g.getMembers();
		for (IAnimateElement member : members) {
			if (member.isDead())
				continue;
			final AI mas = member.getAIState();
			final AI.AIState mass = mas.getState();
			assert mass != null;
			if (mass == null)
				continue;
			switch (mass) {
			case GUARDING:
			case WANDERING:
			case SLEEPING:
				continue;
			case HUNTING:
				final IAnimateElement hunted = mas.getHunted();
				if (hunted != null)
					return hunted;
				continue;
			}
		}
		return null;
	}

}
