package com.hgames.shared.scheduling;

import static com.hgames.shared.level.LevelUtils.hasLOS;
import static com.hgames.shared.level.LevelUtils.neighborTo;
import static com.hgames.shared.level.LevelUtils.onMapCellKind;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

import com.hgames.shared.AIState;
import com.hgames.shared.Coords;
import com.hgames.shared.Directions;
import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.IRace.Intelligence;
import com.hgames.shared.Tags;
import com.hgames.shared.TryMoveResult;
import com.hgames.shared.Utils;
import com.hgames.shared.Utils.CoordAndDistance;
import com.hgames.shared.attack.ISpell;
import com.hgames.shared.attack.ISpellSolver;
import com.hgames.shared.grid.Grid;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IAnimateElement.Attributes;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.group.IGroup;
import com.hgames.shared.level.Level;
import com.hgames.shared.monster.IGuardable;
import com.hgames.shared.monster.MKind;
import com.hgames.shared.monster.MonsterAIState;
import com.hgames.shared.pool.HPool;
import com.hgames.shared.team.Team;

import squidpony.squidai.DijkstraMap;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.LOS;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * The event that makes a monster take its turn.
 * 
 * @author smelC
 * 
 * @param <T>
 *            The type of colors
 */
public class MonsterTurnEvent<T> extends IEvent.Skeleton<T> {

	public final IAnimateElement monster;

	private Coord initialPosition;
	private Level<?> initialLevel;

	private boolean unschedule = false;

	protected final int GUARDING_DISTANCE = 4;

	private static final long serialVersionUID = -6172926692433671861L;

	public MonsterTurnEvent(Game<T> game, IAnimateElement monster) {
		super(game);
		this.monster = monster;
	}

	@Override
	public EventKind getEventKind() {
		return EventKind.MONSTER_TURN;
	}

	@Override
	public boolean permanent() {
		return false;
	}

	@Override
	public/* @Nullable */IEvent next() {
		if (unschedule) {
			Global.log(Tags.GAME, "Unscheduling " + this, true);
			return null;
		} else
			return monster.isDead() ? null : duplicate();
	}

	@Override
	public int getDelay() {
		return monster.getDelay();
	}

	@Override
	public void run() {
		// final long start = System.nanoTime();
		initialPosition = monster.toCoord();
		initialLevel = monster.getLevel();

		run0();

		/* If monster isn't flying and is on a chasm, make him fall */

		final Level<?> finalLevel = monster.getLevel();
		if (finalLevel != null) {
			final Coord finalPosition = monster.toCoord();
			final IMapCell mc = finalLevel.grid.map[finalPosition.x][finalPosition.y];
			switch (mc.getKind()) {
			case CHASM:
				final MKind mk = monster.getMonsterKind();
				if (!mk.isFlying()) {
					/* Make him fall */
					game.extras.fallToNextLevel(monster);
				}
				break;
			case FLOOR:
				/* Nothing to do */
				break;
			case WALL:
				assert false;
				break;
			}
		}

		// final long end = System.nanoTime();
		// System.out.println(
		// monster.toString() + " played in " +
		// TimeUnit.NANOSECONDS.toMillis(end - start) + "ms");
	}

	private void run0() {
		// if (Global.DEBUG)
		// Global.log(Tags.GAME, "Turn of " + monster);

		if (monster.isDead())
			/* Monster was killed since its last turn */
			return;

		final Level<?> level = monster.getLevel();
		if (level == null)
			return;

		/*
		 * We tick the monster's turn before its turn, like players (see
		 * Game#prePlayerTurn)
		 */
		final boolean change = IAnimateElement.Util.tickTurn(monster);
		if (change) {
			game.requestRendering();
			if (monster.isDead()) {
				/* Required to make the monster disappear */
				game.putMapsForPlayers(true);
				game.writeInInfoPanel(game.getGlobal().messages.theFooDiesOfPoisoning(monster), null);
				level.remove(monster, true, null);
				return;
			}
		}

		if (IAnimateElement.Util.isParalyzed(monster))
			/* Easy */
			return;

		final MonsterAIState mas = (MonsterAIState) monster.getAIState();

		switch (mas.getState()) {
		case GUARDING: {
			final Coord guarded = mas.getGuarded();
			final IGuardable ig = guarded == null ? null
					: level.grid.map[guarded.x][guarded.y].getGuardable();
			if (ig == null) {
				/* Happens if guarding becomes uninteresting */
				startWander(level, mas, chooseWanderingTarget());
			} else {
				IAnimateElement hunted = mas.getHunted();
				if (hunted == null)
					hunted = chooseFreshHuntingTarget(level);
				if (hunted == null)
					/* Continue guarding */
					tryGuarding(mas);
				else {
					if (!tryHuntingWhenGuarding(hunted))
						/* Looks like I should guard after all */
						tryGuarding(mas);
					/* else I hunted */
				}
			}
			return;
		}
		case HUNTING: {
			tryHunting(mas);
			return;
		}
		case SLEEPING:
			/* Nothing to do */
			return;
		case WANDERING: {
			final IAnimateElement hunted = chooseFreshHuntingTarget(level);
			if (hunted == null) {
				/* Let's see if this monster could guard something */
				final Coord g = chooseFreshGuardingTarget(level);
				if (g == null) {
					/* Cannot hunt, cannot guard; let's keep wandering */
					/* @Nullable */
					Coord target = mas.getPathEnd();
					final boolean novel = target == null || target.equals(monster.toCoord());
					if (novel)
						/*
						 * Monster has no target, or reached its existing
						 * target. Choose a new one.
						 */
						target = chooseWanderingTarget();
					/* Wander */
					if (novel)
						startWander(level, mas, target);
					else
						tryWander(level, mas, false);
				} else {
					/* Monster starts guarding g */
					/* Let's reach 'g' first */
					mas.setGuarding(g);
					final List<Coord> path = findPathLarge(level, g, GUARDING_DISTANCE, null);
					if (path == null || path.isEmpty())
						return;
					mas.setPath(path);
					followPath(level, mas, false);
				}
			} else
				startHunting(level, mas, hunted);
			return;
		}
		}
		throw new IllegalStateException("Unmatched value: " + mas.getState());
	}

	@Override
	public MonsterTurnEvent<T> duplicate() {
		return new MonsterTurnEvent<T>(game, monster);
	}

	protected void startWander(Level<?> level, MonsterAIState mas, /* @Nullable */Coord target) {
		if (target == null)
			return;
		final Queue<Coord> path = getAStarSearch(level).path(monster.getX(), monster.getY(), target.x,
				target.y);
		if (Global.DEBUG && path != null && !monster.isFlying())
			checkPathIsOnFloorsOnly(true, new ArrayList<Coord>(path));
		// assert pathAvoidWalls(level, path.toArray());
		if (path == null || path.isEmpty()) {
			/* Beuh, stuck */
			return;
		}
		mas.setWandering(path);

		tryWander(level, mas, true);
	}

	protected void tryGuarding(MonsterAIState mas) {
		final boolean increaseFrustration = tryGuarding0(mas);
		if (increaseFrustration) {
			mas.incFrustation(false);
			if (mas.tooMuchFrustrated(false))
				/* Stop guarding */
				mas.setWandering(null);
		} else
			mas.resetFrustration(false);
	}

	protected void tryWander(Level<?> level, MonsterAIState mas, boolean initial) {
		final boolean increaseFrustation = followPath(level, mas, false);
		if (increaseFrustation) {
			mas.incFrustation(false);
			if (mas.tooMuchFrustrated(false))
				mas.setWandering(null);
		} else
			mas.resetFrustration(false);
	}

	/**
	 * @return Whether frustration should be increased
	 */
	private boolean tryGuarding0(MonsterAIState mas) {
		assert mas.getGuarded() != null;
		Coord peek = mas.peekPath();
		if (peek == null || peek.isAdjacent(mas.getGuarded()))
			/* No path, or path reached 'guarded' */
			mas.setPath(findGuardingPath(mas));
		peek = mas.peekPath();
		if (peek == null) {
			doRandomMove();
			return true;
		}
		return followPath(monster.getLevel(), mas, false);
	}

	/**
	 * @return Whether something was done
	 */
	private boolean tryHuntingWhenGuarding(IAnimateElement hunted) {
		/* Should I hunt or should I guard ? */
		if (monster.getLevel() != hunted.getLevel())
			/* I should guard, since target is not in my level */
			return false;
		final MonsterAIState mas = (MonsterAIState) monster.getAIState();
		final Coord guarded = mas.getGuarded();
		final Coord me = monster.toCoord();
		final Coord target = hunted.toCoord();
		final double distanceToGuarded = guarded.distance(me);
		final double distanceToHunted = me.distance(target);
		if (distanceToHunted < distanceToGuarded) {
			/* 'hunted' is trying to lurk me away */
			if (attackAtDistance(game.getStableRNG(), hunted))
				/* I'm a spell caster, or range attacker; and I could attack */
				return true;
			else {
				if (me.isAdjacent(target)) {
					/* Hey it looks like I can hit him anyway */
					final Direction toGoTo = me.toGoTo(target);
					final boolean consumed = tryMove(toGoTo);
					if (consumed)
						return true;
					/* weird */
				}
				return !tryGuarding0(mas);
			}
		} else {
			/* Set 'hunted' */
			mas.setHunting(hunted, false);
			final boolean frustrated = tryHunting0(mas, false);
			return !frustrated;
		}
	}

	/**
	 * @return Whether frustration must be increased.
	 */
	protected boolean followPath(Level<?> level, MonsterAIState mas, boolean rec) {
		final Coord start = monster.toCoord();
		Coord next = mas.peekPath();
		if (next == null) // ||
							// wallOrOccupied(level.grid.getMap()[next.x][next.y]))
			return true;

		if (next.equals(start)) {
			mas.pollPath();
			return false;
		}

		if (!Coords.isAdjacent(start, next)) {
			/* The path has a hole */
			final List<Coord> path = findPathLarge(level, next, null, null);
			if (path == null || path.isEmpty())
				return true;
			final boolean useful = mas.addPathPrefix(path);
			if (!useful)
				return true;
			next = path.get(0);
		}

		assert Coords.isAdjacent(start, next);

		final Direction[] ds = getDirection(monster, next);
		/*
		 * We do not need to check whether diagonal movements are possible,
		 * because if a diagonal move isn't possible, 'ds' contains the
		 * alternatives.
		 */
		for (Direction d : ds) {
			final boolean success = tryMove(d);
			if (success) {
				/*
				 * Maybe we did not reach 'next' (0 < roll), but we progressed
				 * anyway; so let's record it to avoid a loop. Anyway, if
				 * there's a hole in the path, we'll fill it in the next turn.
				 */
				mas.pollPath();
				return false;
			}
		}

		if (rec)
			/* Do not loop forever */
			return true;

		final int d = Math.min(getRecoveryDistance(), mas.getPath().size() - 1);
		final List<Coord> path = findPathLarge(level, mas.getPath().get(d), d + 1, null);
		if (path == null || path.isEmpty())
			/* This sucks */
			return true;
		mas.replacePathStart(path);
		return followPath(level, mas, true);
	}

	protected void startHunting(Level<?> level, MonsterAIState mas, IAnimateElement target) {
		mas.setHunting(target, true);
		tryHunting(mas);
	}

	protected void tryHunting(MonsterAIState mas) {
		final boolean increaseFrustration = tryHunting0(mas, false);
		if (increaseFrustration) {
			mas.incFrustation(false);
			if (mas.tooMuchFrustrated(false))
				mas.setWandering(null);
		} else
			mas.resetFrustration(false);

		final IAnimateElement hunted = mas.getHunted();
		if (hunted != null) {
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

	/**
	 * @return Whether frustration must be increased.
	 */
	private boolean tryHunting0(MonsterAIState mas, boolean changeStateIfFailing) {
		final Level<?> level = monster.getLevel();
		if (level == null) {
			Global.errLog(Tags.GAME, "Unexpecteds state in " + getClass().getSimpleName()
					+ "::tryHunting0: monster has no Level");
			return false;
		}

		final Coord mpos = monster.toCoord();
		final IAnimateElement hunted = mas.getHunted();
		if (hunted == null) {
			/* Should not happen */
			Global.errLog(Tags.GAME,
					"Unexpected but harmless state in " + getClass().getSimpleName() + ".tryHunting");
			return true;
		}

		{
			/* Handle that target might have left the level */
			final Level<?> hlevel = hunted.getLevel();
			if (hlevel == null) {
				Global.errLog(Tags.GAME, "Unexpecteds state in " + getClass().getSimpleName()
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
					final Coord dest = findClosestWalkableToMoveTo(level, stairToTake, false);
					if (dest == null)
						return true;
					final List<Coord> path = findPathLarge(level, dest,
							(int) Math.ceil(mpos.distance(stairToTake)), null);
					if (path == null || path.isEmpty())
						return true;
					/* Because the stair cannot be walked on */
					assert !path.get(path.size() - 1).equals(stairToTake);
					path.add(stairToTake);
					mas.setPath(path);
				}

				final LinkedList<Coord> road = mas.getPath();
				return road == null || road.isEmpty() ? true : goToOrHit(road.getFirst(), true);
			}
		}

		{
			if (!monster.isFlying() && onMapCellKind(hunted, IMapCell.Kind.CHASM)) {
				final LinkedList<Coord> path = mas.getPath();
				if (path != null && !path.isEmpty() && !neighborTo(monster, IMapCell.Kind.CHASM))
					/* I'm not on the chasm's edge; let's finish my path */
					return goToOrHit(path.get(0), true);
				else {
					/*
					 * Damn, my target is trying to flee from me by going over a
					 * chasm
					 */
					final List<Coord> road = handleFlyingHuntedTargetWhileImNot(hunted);
					if (road != null && !road.isEmpty()) {
						mas.setPath(road);
						return goToOrHit(road.get(0), true);
					} else
						return true;
				}
			}
		}

		final int preferredDistance = monster.getPreferredAttackDistance();

		final List<Coord> path;

		final Coord target = hunted.toCoord();
		if (mpos.isAdjacent(target)) {
			if (preferredDistance <= 1 || monster.isMostlyContactFighter()) {
				/*
				 * Let's hit 'target' or do the last move if blocked by a
				 * diagonal obstacle
				 */
				return goToOrHit(target, false);
			} else {
				/* a ranged attacker close to its target: try to flee */
				path = findFleePath(level, target);
			}
		} else {
			final double distance = mpos.distance(target);
			final boolean mostlyContactFighter = monster.isMostlyContactFighter();
			if ((int) Math.ceil(distance) <= preferredDistance
					&& attackAtDistance(game.getStableRNG(), hunted)) {
				/* At a correct distance and could attack */
				return false;
			} else if (!mostlyContactFighter) {
				/* Too close and not a contact fighter. Let's flee. */
				path = findFleePath(level, target);
			} else {
				/*
				 * Too far or at distance but could not attack and a contact
				 * fighter, let's find an attack path. We do not use a previous
				 * result, since the target can move.
				 */
				path = findAttackPath(level, hunted.toCoord(), mostlyContactFighter ? 1 : preferredDistance,
						null);
			}
		}

		if (path == null || path.isEmpty())
			return true;

		/* Give path's ownership to 'mas' */
		mas.setPath(path);
		return goToOrHit(path.get(0), true);
	}

	private List<Coord> handleFlyingHuntedTargetWhileImNot(IAnimateElement hunted) {
		/*
		 * Let's try to find a walkable cell, that is the closest to the target;
		 * and go there
		 */
		final Coord target = hunted.toCoord();
		final Global global = game.getGlobal();
		final HPool pool = global.pool;
		final ArrayList<Coord> disc = pool.obtainALC();
		final PriorityQueue<CoordAndDistance> queue = pool.obtainPQCAD();
		try {
			DungeonUtility.circle(monster.getX(), monster.getY(), 4, disc);
			final int bound = disc.size();
			for (int i = 0; i < bound; i++) {
				final Coord inDisc = disc.get(i);
				if (!canBeOn(inDisc.x, inDisc.y, true))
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
					return findPathLarge(monster.getLevel(), whereToGo, -1, null);
			}
		} finally {
			pool.freeALC(disc);
			pool.freePQCAD(queue);
		}
	}

	/**
	 * @param next
	 * @param pollPath
	 * @return Whether frustration must be increased.
	 */
	private boolean goToOrHit(Coord next, boolean pollPath) {
		final MonsterAIState mas = (MonsterAIState) monster.getAIState();
		/*
		 * We do not need to check whether diagonal movements are possible,
		 * because if a diagonal move isn't possible, 'getDirection' returns the
		 * alternatives.
		 */
		for (Direction d : getDirection(monster, next)) {
			if (tryMove(d)) {
				if (pollPath)
					mas.pollPath();
				return false;
			}
		}

		return true;
	}

	/**
	 * @return Whether an attack could be done.
	 */
	private boolean attackAtDistance(RNG stable, IAnimateElement target) {
		/* Callers do this check, but we're defensive for future callers */
		if (monster.getLevel() != target.getLevel())
			return false;

		final Attributes attrs = monster.getAttributes();
		if (attrs == null || attrs.spellBook == null)
			return false;
		for (ISpell spell : stable
				.getRandomStartIterable(new ArrayList<ISpell>(attrs.spellBook.getSpells()))) {
			final ISpellSolver<T> isa = new ISpellSolver.Impl<T>(game, monster, target, spell);
			isa.solve();
			if (isa.wasCast()) {
				game.resolve(isa, true);
				return true;
			}
		}
		return false;
	}

	protected boolean tryMove(Direction d) {
		if (!canBeOn(monster.getX() + d.deltaX, monster.getY() + d.deltaY, false))
			/* Do not fall into a chasm if not flying */
			return false;
		final TryMoveResult res = game.tryMove(monster, d, null);
		final Global global = game.getGlobal();
		assert global != null;
		switch (res) {
		case CONSUMED: {
			final Coord positionNow = monster.toCoord();
			final Level<?> levelNow = monster.getLevel();
			for (IAnimateElement player : game.getPlayers(false)) {
				final Level<?> pLevel = player.getLevel();
				if (initialLevel != pLevel && levelNow != pLevel)
					continue;
				if (pLevel == null)
					continue;
				final Boolean visibleByPlayersFOV = pLevel.visibleByPlayersFOV(initialPosition);
				if (global.omniscient || (visibleByPlayersFOV == null || visibleByPlayersFOV)
						|| pLevel.visibleByPlayersFOV(positionNow) || player.getAttributes().hasTelepathy()) {
					game.putMapsForPlayers(true);
					game.putStatusPanel(player, true, true);
					break;
				}
			}
			return true;
		}
		case NOT_CONSUMED:
			return false;
		case UNSCHEDULE_ME:
			unschedule = true;
			return false;
		}
		throw Utils.newUnmatchedISE(res);
	}

	protected/* @Nullable */Coord chooseWanderingTarget() {
		final Level<?> current = monster.getLevel();
		if (current == null)
			/* Weird */
			return null;
		final Coord gtarget = getWanderingTarget(monster.getGroup());
		if (gtarget == null) {
			final boolean waterborn = monster.getMonsterKind().isWaterborn();
			return game.getGlobal().detailRNG.getRandomElement(current.getMonstersWalkables(waterborn));
		} else
			/* Take target from group */
			return gtarget;
	}

	protected/* @Nullable */IAnimateElement chooseFreshHuntingTarget0(Level<?> level) {
		final Coord start = monster.toCoord();
		final IAnimateElement gtarget = getHuntingTarget(monster.getGroup());
		if (gtarget != null)
			/* Take target from group */
			return gtarget;
		final boolean iFly = monster.isFlying();
		final Intelligence intel = monster.getRace().getIntelligence();
		final List<IAnimateElement> players = game.getPlayers(true);
		switch (intel) {
		case DUMB: {
			if (players.isEmpty())
				return null;
			final IAnimateElement target = game.getGlobal().detailRNG.getRandomElement(players);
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

	/**
	 * @param length
	 *            The bound on the returned path's size, or anything negative to
	 *            use a default value.
	 * @param measurement
	 *            The measurement to use, or null to default to chebyshev.
	 */
	protected List<Coord> findPathLarge(Level<?> level, Coord target, /* @Nullable */Integer length,
			/* @Nullable */ DijkstraMap.Measurement measurement) {
		assert level != null;
		final DijkstraMap dijkstraMap = getDijkstraMap(level);
		final Team team = monster.getTeam();
		final Set<Coord> enemies = level.getEnemiesOf(team);
		final Set<Coord> allies = level.getTeamCoords(team);
		final HPool pool = game.getGlobal().pool;
		final HashSet<Coord> impassable = pool.obtainSC();
		try {
			impassable.addAll(enemies);
			impassable.addAll(allies);
			final DijkstraMap.Measurement save = dijkstraMap.measurement;
			if (measurement != null)
				dijkstraMap.measurement = measurement;
			final List<Coord> path = dijkstraMap.findPathLarge(1, length == null ? 16 : length, impassable,
					allies, monster.toCoord(), target);
			/* Restore */
			dijkstraMap.measurement = save;
			return path;
		} finally {
			pool.freeSC(impassable);
		}
	}

	protected List<Coord> findFleePath(Level<?> level, Coord fearSource) {
		final DijkstraMap dijkstraMap = getDijkstraMap(level);
		final Team team = monster.getTeam();
		final Set<Coord> enemies = level.getEnemiesOf(team);
		final Set<Coord> allies = level.getTeamCoords(team);
		final Set<Coord> impassable = new HashSet<Coord>(enemies.size() + allies.size());
		impassable.addAll(enemies);
		impassable.addAll(allies);
		final List<Coord> path = dijkstraMap.findFleePathLarge(1, 6, 1.2, impassable, allies,
				monster.toCoord(), fearSource);
		return path;
	}

	protected List<Coord> findAttackPath(Level<?> level, Coord target, int preferredRange,
			/* @Nullable */ Integer length) {
		final DijkstraMap dMap = getDijkstraMap(level);
		final Team team = monster.getTeam();
		assert target != null;
		final Set<Coord> enemies = level.getEnemiesOf(team);
		final Set<Coord> allies = level.getTeamCoords(team);
		final HPool pool = game.getGlobal().pool;
		final HashSet<Coord> impassable = pool.obtainSC();
		try {
			impassable.addAll(enemies);
			impassable.addAll(allies);
			final List<Coord> path = dMap.findAttackPath(
					(int) Math.round(monster.getRace().getSightDistance()), preferredRange, (LOS) null,
					impassable, allies, monster.toCoord(), target);
			if (Global.DEBUG && !monster.isFlying())
				checkPathIsOnFloorsOnly(false, path);
			return path;
		} finally {
			pool.freeSC(impassable);
		}
	}

	protected/* @Nullable */Collection<Coord> findGuardingPath(MonsterAIState mas) {
		final Level<?> l = monster.getLevel();
		assert l != null;

		final RNG stable = game.getStableRNG();

		final Coord guarded = mas.getGuarded();
		assert guarded != null;

		int frustration = 0;

		while (frustration < 16) {
			frustration++;

			final int xdiff = stable.between(-GUARDING_DISTANCE, GUARDING_DISTANCE + 1);
			final int ydiff = stable.between(-GUARDING_DISTANCE, GUARDING_DISTANCE + 1);

			final int x = guarded.x + xdiff;
			final int y = guarded.y + ydiff;

			if (!l.grid.isInGrid(x, y))
				continue;

			List<Coord> result = findPathLarge(l, Coord.get(x, y), GUARDING_DISTANCE * 2, null);
			if (result != null && !result.isEmpty())
				return result;
		}

		return null;
	}

	protected int getRecoveryDistance() {
		return 8;
	}

	private/* @Nullable */IAnimateElement chooseFreshHuntingTarget(Level<?> level) {
		final IAnimateElement chosen = chooseFreshHuntingTarget0(level);
		if (chosen == null)
			return null;
		else
			return hasLOS(level, monster, chosen.toCoord()) ? chosen : null;
	}

	private/* @Nullable */Coord chooseFreshGuardingTarget(Level<?> level) {
		if (monster.getRace().getIntelligence() == Intelligence.DUMB)
			/* Dumb monsters never guard anything */
			return null;

		final Grid grid = level.grid;
		final IMapCell[][] map = grid.map;
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;

		final MKind mKind = monster.getMonsterKind();

		final Coord cm = monster.toCoord();
		/* Let's look around */
		for (int xdiff = -GUARDING_DISTANCE; xdiff <= GUARDING_DISTANCE; xdiff++) {
			for (int ydiff = -GUARDING_DISTANCE; ydiff <= GUARDING_DISTANCE; ydiff++) {
				final int x = cm.x + xdiff;
				final int y = cm.y + ydiff;
				if (x < 0 || width <= x || y < 0 || height <= y)
					/* off grid */
					continue;
				final IGuardable guardable = map[x][y].getGuardable();
				if (guardable == null || !mKind.interestedInGuarding(guardable))
					continue;
				final Coord xy = Coord.get(x, y);
				if (level.hasGuardian(xy))
					/* Some other monster is guarding it */
					continue;
				if (!hasLOS(level, monster, xy))
					/* I don't see it :-( */
					continue;
				/* Hey I can guard it! */
				return xy;
			}
		}

		return null;
	}

	/**
	 * @param level
	 *            The level to which {@code c} belongs.
	 * @param c
	 *            Some coordinate, that may be unwalkable (stair).
	 * @param deepWater
	 *            Whether deep water is acceptable
	 * @return A coordinate adjacent to {@code c}, that can be walked on, and
	 *         from which it is possible to move to {@code c}. The closest to
	 *         the monster is being returned.
	 */
	private /* @Nullable */ Coord findClosestWalkableToMoveTo(Level<?> level, Coord c, boolean deepWater) {
		final Queue<CoordAndDistance> candidates = new PriorityQueue<CoordAndDistance>(1,
				CoordAndDistance.COMP);
		final IMapCell[][] map = level.grid.map;
		final Coord mcoord = monster.toCoord();
		for (Direction dir : Direction.OUTWARDS) {
			final Coord d = c.translate(dir);
			if (!DungeonUtility.inLevel(map, d))
				continue;
			switch (map[d.x][d.y].getTerrainKind()) {
			case ALTAR:
			case BARREL:
			case CHEST:
			case FORGE:
			case WALL:
			case STAIR_DOWN:
			case STAIR_UP:
				continue;
			case CHASM:
				if (!monster.isFlying())
					continue;
				//$FALL-THROUGH$
			case WATER:
				if (!deepWater)
					continue;
				//$FALL-THROUGH$
			case EMPTY:
			case DOOR:
			case GRASS:
			case SHALLOW_WATER:
				if (!dir.isDiagonal()
						|| level.grid.isDiagonalMoveStaticallyPossible(d.x, d.y, dir.opposite()) == null)
					candidates.add(new CoordAndDistance(d, d.distance(mcoord)));
				continue;
			}
			throw Utils.newUnmatchedISE(map[d.x][d.y].getTerrainKind());
		}
		return candidates.isEmpty() ? null : candidates.remove().c;
	}

	private void doRandomMove() {
		final Level<?> l = monster.getLevel();
		if (l == null)
			return;

		final IMapCell[][] map = l.grid.map;
		final Coord base = monster.toCoord();

		final RNG stable = game.getStableRNG();
		final Direction[] dirs = Direction.values();

		int frustration = 0;
		while (frustration < 3) {
			frustration++;

			final Direction d = stable.getRandomElement(dirs);
			final Coord dest = base.translate(d);
			final int x = dest.x;
			final int y = dest.y;
			if (!l.grid.isInGrid(x, y))
				continue;
			final IMapCell mc = map[x][y];
			switch (mc.getKind()) {
			case WALL:
				continue;
			case CHASM:
				if (!monster.isFlying())
					continue;
				//$FALL-THROUGH$
			case FLOOR:
				final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) map[x][y];
				if (stack.getWalker() == null) {
					/* Do the move */
					tryMove(d);
					return;
				}
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
	}

	protected AStarSearch getAStarSearch(Level<?> level) {
		return level.getAStarSearch(monster.getMonsterKind());
	}

	protected DijkstraMap getDijkstraMap(Level<?> level) {
		return level.getDijkstraMap(monster.getMonsterKind());
	}

	@Override
	public String toString() {
		return "Turn of " + monster;
	}

	private /* @Nullable */ IAnimateElement getHuntingTarget(/* @Nullable */ IGroup g) {
		if (g == null)
			return null;
		final Set<IAnimateElement> members = g.getMembers();
		for (IAnimateElement member : members) {
			if (member.isDead())
				continue;
			final AIState ais = member.getAIState();
			if (ais instanceof MonsterAIState) {
				final MonsterAIState mas = (MonsterAIState) ais;
				final MonsterAIState.State mass = mas.getState();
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
				throw Utils.newUnmatchedISE(mass);
			}
		}
		return null;
	}

	private /* @Nullable */ Coord getWanderingTarget(/* @Nullable */ IGroup g) {
		if (g == null)
			return null;
		final Set<IAnimateElement> members = g.getMembers();
		for (IAnimateElement member : members) {
			if (member.isDead())
				continue;
			final AIState ais = member.getAIState();
			if (ais instanceof MonsterAIState) {
				final MonsterAIState mas = (MonsterAIState) ais;
				final MonsterAIState.State mass = mas.getState();
				if (mass == null)
					continue;
				switch (mass) {
				case GUARDING:
				case HUNTING:
				case SLEEPING:
					continue;
				case WANDERING:
					final Coord end = mas.getPathEnd();
					/* 'rhs': avoid getting stuck in packs */
					if (end != null && !oneOfThemIsAt(members, end)) {
						return end;
					}
					continue;
				}
				throw Utils.newUnmatchedISE(mass);
			}
		}
		return null;
	}

	private boolean canBeOn(int x, int y, boolean checkWalker) {
		final Level<?> level = monster.getLevel();
		if (level == null)
			return false;
		if (x < 0 || y < 0)
			return false;
		final int width = level.grid.map.length;
		if (width <= x)
			return false;
		final int height = width == 0 ? 0 : level.grid.map[0].length;
		if (height <= y)
			return false;
		final IMapCell mc = level.grid.map[x][y];
		switch (mc.getKind()) {
		case CHASM:
			if (!monster.isFlying())
				return false;
			//$FALL-THROUGH$
		case FLOOR:
			final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) mc;
			return !checkWalker || cof.getWalker() == null;
		case WALL:
			return false;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private void checkPathIsOnFloorsOnly(boolean wanderingOrHunting, List<Coord> path) {
		if (path == null)
			return;
		final Level<?> level = monster.getLevel();
		if (level == null)
			return;
		for (Coord c : path) {
			if (c == null)
				continue;
			final IMapCell mc = level.grid.map[c.x][c.y];
			switch (mc.getKind()) {
			case CHASM:
				Global.errLog(Tags.GAME, (wanderingOrHunting ? "Wandering" : "Hunting")
						+ " coord is on a chasm for a walking monster: " + c + ": " + monster);
				continue;
			case FLOOR:
			case WALL:
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
	}

	private static boolean oneOfThemIsAt(Iterable<? extends IAnimateElement> aes, Coord c) {
		for (IAnimateElement ae : aes) {
			if (ae.toCoord().equals(c))
				return true;
		}
		return false;
	}

	private static final Direction[] EMPTY_DIRS = new Direction[0];
	private static final Direction[] THREE_DIRS = new Direction[3];

	/**
	 * @return The directions (by order of bestness) for {@code e} to go to
	 *         {@code next}.
	 */
	private static Direction[] getDirection(IAnimateElement e, Coord next) {
		final int startx = e.getX();
		final int starty = e.getY();
		clearThreeDirs();
		Direction[] result = Directions.toGoTo(startx, starty, next.getX(), next.getY(), THREE_DIRS);
		if (result == null)
			result = EMPTY_DIRS;
		return result;
	}

	private static void clearThreeDirs() {
		for (int i = 0; i < THREE_DIRS.length; i++)
			THREE_DIRS[i] = null;
	}

	static class TargetAndDistance {
		final IAnimateElement target;
		final double distance;

		static final Comparator<TargetAndDistance> COMP = new Comparator<TargetAndDistance>() {
			@Override
			public int compare(TargetAndDistance o1, TargetAndDistance o2) {
				return Double.compare(o1.distance, o2.distance);
			}
		};

		TargetAndDistance(IAnimateElement target, double distance) {
			this.target = target;
			this.distance = distance;
		}
	}
}
