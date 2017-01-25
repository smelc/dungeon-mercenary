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
import com.hgames.shared.attack.ISpell;
import com.hgames.shared.attack.ISpell.SpellKind;
import com.hgames.shared.attack.ISpellSolver;
import com.hgames.shared.attack.SpellSolver;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.group.IGroup;
import com.hgames.shared.level.Level;
import com.hgames.shared.monster.AI;
import com.hgames.shared.pool.HPool;
import com.hgames.shared.scheduling.MonsterTurnEvent.TargetAndDistance;
import com.hgames.shared.team.Team;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;

/**
 * Methods implementing hunting of monsters.
 * 
 * @author smelC
 */
public class Hunting {

	/** Do not access directly, use {@link Hunting#getTadQueue()} */
	static private PriorityQueue<TargetAndDistance> tadQueue;

	static void startHunting(MonsterTurnEvent<?> mte, Level<?> level, AI mas, IAnimate target) {
		mas.setHunting(target, true);
		tryHunting(mte, mas);
	}

	static void tryHunting(MonsterTurnEvent<?> mte, AI mas) {
		final boolean increaseFrustration = huntTarget(mte, mas, false);
		if (increaseFrustration) {
			mas.incFrustation(false);
			if (mas.tooMuchFrustrated(false))
				mas.setWandering(null);
		} else
			mas.resetFrustration(false);

		final IAnimate hunted = mas.getHunted();
		if (hunted != null) {
			final IAnimate monster = mte.getMonster();
			final Level<?> mine = monster.getLevel();
			final Level<?> other = hunted.getLevel();
			if (mine == other) {
				if (!mine.grid.calculateLOS(monster, hunted))
					mas.incFrustation(true);
				if (monster.getRace().getIntelligence()
						.getMemory() < (int) Math.floor(monster.toCoord().distance(hunted.toCoord()))) {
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

	/** @return Whether frustration must be increased. */
	static <T> boolean huntTarget(MonsterTurnEvent<T> mte, AI mas, boolean changeStateIfFailing) {
		final IAnimate monster = mte.getMonster();
		final Level<?> level = monster.getLevel();
		if (level == null) {
			Global.errLog(Tags.AI, "Unexpecteds state in " + Hunting.class.getSimpleName()
					+ "::tryHunting0: monster has no Level");
			return false;
		}

		final Coord mpos = monster.toCoord();
		final IAnimate hunted = mas.getHunted();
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
				if (monster.getMonsterKind().isWaterborn())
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
			/* /handler that target might have left the level */
		}

		{
			if (!monster.isFlying() && onMapCellKind(hunted, IMapCell.MapCellKind.CHASM)) {
				final LinkedList<Coord> path = mas.getPath();
				if (path != null && !path.isEmpty() && !neighborTo(monster, IMapCell.MapCellKind.CHASM))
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

		final HPool pool = mte.game.getGlobal().pool;
		final int preferredDistance = monster.getPreferredAttackDistance();

		final List<Coord> path;

		final Coord target = hunted.toCoord();
		if (mpos.isAdjacent(target)) {
			if (preferredDistance <= 1 || monster.isMostlyContactFighter()) {
				/*
				 * Let's hit 'target' or do the last move if blocked by a
				 * diagonal obstacle
				 */
				return mte.goToOrHit(target, false);
			} else {
				/* a ranged attacker close to its target: try to flee */

				if (teleport(mte, hunted))
					return false;

				final List<Coord> tentative = MonsterTurnEvent.findFleePath(pool, monster, target);
				if (tentative == null || tentative.isEmpty()) {
					/* Try to recover */
					final Direction dir = mte.findFleeDirection(hunted);
					final Coord dest = mpos.translate(dir);
					if (dir == Direction.NONE || !mte.canBeOn(dest.x, dest.y, true, true)) {
						/* Fail nevertheless */
						path = tentative;
					} else {
						/* Successful recovery */
						path = new LinkedList<Coord>();
						path.add(dest);
					}
				} else
					path = tentative;
			}
		} else {
			final double distance = mpos.distance(target);
			final boolean mostlyContactFighter = monster.isMostlyContactFighter();
			final int actualDistance = (int) Math.ceil(distance);
			final boolean atOrBelowPreferredDistance = actualDistance <= preferredDistance;
			if (atOrBelowPreferredDistance && mte.attackAtDistance(mte.game.getStableRNG(), hunted)) {
				/* At a correct distance and could attack */
				return false;
			}

			if (!mostlyContactFighter && atOrBelowPreferredDistance) {
				/*
				 * Too close, could not attack, and not a contact fighter. Let's
				 * flee.
				 */

				if (teleport(mte, hunted))
					return false;

				path = MonsterTurnEvent.findFleePath(pool, monster, target);
			} else {
				/*
				 * Too far or at distance but could not attack, or a contact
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

	static /* @Nullable */IAnimate chooseFreshHuntingTarget(MonsterTurnEvent<?> mte, Level<?> level) {
		final IAnimate chosen = chooseFreshHuntingTarget0(mte, level);
		if (chosen == null)
			return null;
		else {
			final IAnimate monster = mte.getMonster();
			if (monster.getAttributes().isTelepathic())
				return chosen;
			if (hasLOS(level, monster, chosen.toCoord()))
				return chosen;
			return null;
		}
	}

	private static List<Coord> handleFlyingHuntedTargetWhileImNot(MonsterTurnEvent<?> mte, IAnimate hunted) {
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
			final IAnimate monster = mte.getMonster();
			DungeonUtility.circle(monster.getX(), monster.getY(), 4, disc);
			final int bound = disc.size();
			for (int i = 0; i < bound; i++) {
				final Coord inDisc = disc.get(i);
				if (!mte.canBeOn(inDisc.x, inDisc.y, true, mte.isHuntingTargetOnAnotherLevel()))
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
				if (whereToGo.equals(monster.toCoord()))
					/* Ideal position already */
					return Collections.emptyList();
				else
					return mte.findPathLarge(monster.getLevel(), whereToGo, -1, null);
			}
		} finally {
			pool.freeALC(disc);
			pool.freePQCAD(queue);
		}
	}

	private static <T> boolean teleport(MonsterTurnEvent<T> mte, IAnimate hunted) {
		if (hunted == null)
			return false;
		final IAnimate monster = mte.getMonster();
		/* Try teleporting away if possible */
		final ISpell teleportation = monster.getAttributes().getSpell(SpellKind.TELEPORTATION);
		final boolean canTeleportAway = teleportation != null && teleportation.isReady();
		if (canTeleportAway) {
			final ISpellSolver<T> iss = new SpellSolver<T>(mte.game, monster, hunted, teleportation, null);
			iss.solve();
			if (iss.wasCast()) {
				mte.castTeleportation();
				mte.game.resolve(iss, true);
				return true;
			} else
				return false;
		} else
			return false;
	}

	private static /* @Nullable */IAnimate chooseFreshHuntingTarget0(MonsterTurnEvent<?> mte,
			Level<?> level) {
		final IAnimate monster = mte.getMonster();
		if (monster.getTeam() != Team.MONSTERS) {
			Global.errLog(Tags.AI, "This AI code should only apply to monsters. Found: " + monster.getTeam());
			return null;
		}
		final Coord start = monster.toCoord();
		final IAnimate gtarget = getHuntingTargetFromGroup(monster.getGroup());
		if (gtarget != null)
			/* Take target from group */
			return gtarget;
		final Intelligence intel = monster.getRace().getIntelligence();
		final List<IAnimate> players = mte.game.getPlayers(true);
		switch (players.size()) {
		case 0:
			return null;
		case 1:
			/* Avoid allocating */
			final IAnimate only = players.get(0);
			return isValidTarget(monster, only) ? only : null;
		default:
			switch (intel) {
			case DUMB: {
				final IAnimate some = mte.game.getGlobal().detailRNG.getRandomElement(players);
				return isValidTarget(monster, some) ? some : null;
			}
			case NORMAL:
			case SMART: {
				final PriorityQueue<TargetAndDistance> queue = getTadQueue();
				final int nbp = players.size();
				final HPool pool = mte.game.getGlobal().pool;
				for (int i = 0; i < nbp; i++) {
					final IAnimate player = players.get(i);
					if (!isValidTarget(monster, player))
						continue;
					final TargetAndDistance tnd = pool.obtainTnD();
					tnd.target = player;
					tnd.distance = start.distance(player.toCoord());
					queue.add(tnd);
				}
				final TargetAndDistance td = queue.isEmpty() ? null : queue.poll();
				if (td == null) {
					return null;
				} else {
					final IAnimate result = td.target;
					pool.freeTnD(td);
					while (!queue.isEmpty())
						pool.freeTnD(queue.poll());
					return result;
				}
			}
			}
			throw Utils.newUnmatchedISE(intel);
		}
	}

	static boolean isValidTarget(IAnimate attacker, IAnimate target) {
		if (target == null || target.isDead())
			return false;
		final boolean iFly = attacker.getMonsterKind().isFlying();
		if (!iFly && onMapCellKind(target, IMapCell.MapCellKind.CHASM))
			/* Do not start hunting a flying target, as I don't fly */
			return false;
		return true;
	}

	private static /* @Nullable */ IAnimate getHuntingTargetFromGroup(/* @Nullable */ IGroup g) {
		if (g == null)
			return null;
		final Set<IAnimate> members = g.getMembers();
		for (IAnimate member : members) {
			if (member.isDead())
				continue;
			final AI mas = member.getAI();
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
				final IAnimate hunted = mas.getHunted();
				if (hunted != null)
					return hunted;
				continue;
			}
		}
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
