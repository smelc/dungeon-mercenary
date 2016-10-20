package com.hgames.shared.scheduling;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

import com.hgames.shared.Coords;
import com.hgames.shared.Directions;
import com.hgames.shared.Game;
import com.hgames.shared.Game.PlayerChangeLevelException;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.TryMoveResult;
import com.hgames.shared.Utils;
import com.hgames.shared.Utils.CoordAndDistance;
import com.hgames.shared.attack.ISpell;
import com.hgames.shared.attack.ISpellSolver;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IAnimate.Attributes;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.gridelement.IMapCell.Floor;
import com.hgames.shared.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.shared.gridelement.IMapCell.MapCellKind;
import com.hgames.shared.level.Level;
import com.hgames.shared.monster.AI;
import com.hgames.shared.monster.AI.AIState;
import com.hgames.shared.monster.IGuardable;
import com.hgames.shared.monster.MKind;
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

	public final IAnimate monster;

	private boolean unschedule = false;

	private static final long serialVersionUID = -6172926692433671861L;

	public MonsterTurnEvent(Game<T> game, IAnimate monster) {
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

		/*
		 * Can happen if monster was put on a chasm by something else (for
		 * example by being pushed by a weapon of force)
		 */
		if (handlePossibleFall())
			return;

		run0();

		handlePossibleFall();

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
		final boolean change = IAnimate.Util.tickTurn(monster);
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

		if (IAnimate.Util.isParalyzed(monster))
			/* Easy */
			return;

		final AI mas = monster.getAI();

		switch (monster.getTeam()) {
		case PLAYER:
			assert false;
			break;
		case MONSTERS:
			break;
		case NEUTRAL:
			final AIState state = mas.getState();
			switch (mas.getState()) {
			case GUARDING:
			case HUNTING:
				Global.errLog(Tags.AI, "A neutral monster is " + state + ". Recovering.");
				Wandering.startWander(this, level);
				return;
			case SLEEPING:
			case WANDERING:
				break;
			}
			break;
		}

		switch (mas.getState()) {
		case SLEEPING:
			/* Nothing to do */
			return;
		case GUARDING: {
			final Coord guarded = mas.getGuarded();
			final IGuardable ig = guarded == null ? null
					: level.grid.map[guarded.x][guarded.y].getGuardable();
			if (ig == null) {
				/* Happens if guarding becomes uninteresting */
				Wandering.startWander(this, level);
			} else {
				IAnimate hunted = mas.getHunted();
				if (hunted == null)
					hunted = Hunting.chooseFreshHuntingTarget(this, level);
				if (hunted == null)
					/* Continue guarding */
					Guarding.tryGuarding(this, mas);
				else {
					if (!Guarding.tryHuntingWhenGuarding(this, hunted))
						/* Looks like I should guard after all */
						Guarding.tryGuarding(this, mas);
					/* else I hunted */
				}
			}
			return;
		}
		case HUNTING: {
			if (monster.getTeam() == Team.NEUTRAL) {
				Global.errLog(Tags.AI, "A neutral monster is hunting. Recovering..");
				Wandering.startWander(this, level);
			} else
				Hunting.tryHunting(this, mas);
			return;
		}
		case WANDERING: {
			final boolean neutral = monster.getTeam() == Team.NEUTRAL;
			final IAnimate hunted = neutral ? null : Hunting.chooseFreshHuntingTarget(this, level);
			if (hunted == null) {
				/* Let's see if this monster could guard something */
				final Coord g = neutral ? null : Guarding.chooseFreshGuardingTarget(this, level);
				if (g == null) {
					/* Cannot hunt, cannot guard; let's keep wandering */
					final Coord target = mas.getPathEnd();
					if (target == null || monster.isAt(target))
						/*
						 * Monster has no target, or reached its existing
						 * target. Choose a new one.
						 */
						Wandering.startWander(this, level);
					else
						Wandering.tryWander(this, level);
				} else {
					/* Monster starts guarding g */
					/* Let's reach 'g' first */
					mas.setGuarding(g);
					final List<Coord> path = findPathLarge(level, g, Guarding.GUARDING_DISTANCE, null);
					if (path != null && !path.isEmpty()) {
						mas.setPath(path);
						followPath(level, mas, false);
					}
				}
			} else
				Hunting.startHunting(this, level, mas, hunted);
			return;
		}
		}
		throw Utils.newUnmatchedISE(mas.getState());
	}

	@Override
	public MonsterTurnEvent<T> duplicate() {
		return new MonsterTurnEvent<T>(game, monster);
	}

	/**
	 * @return Whether frustration must be increased.
	 */
	boolean followPath(Level<?> level, AI mas, boolean rec) {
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

	/**
	 * @param next
	 * @param pollPath
	 * @return Whether frustration must be increased.
	 */
	boolean goToOrHit(Coord next, boolean pollPath) {
		final AI mas = monster.getAI();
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
	boolean attackAtDistance(RNG stable, IAnimate target) {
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

	boolean tryMove(Direction d) {
		if (!canBeOn(monster.getX() + d.deltaX, monster.getY() + d.deltaY, false,
				isHuntingTargetOnAnotherLevel()))
			/* Do not fall into a chasm if not flying */
			return false;
		TryMoveResult res;
		try {
			res = game.tryMove(monster, d, null);
			switch (res) {
			case UNSCHEDULE_ME:
				unschedule = true;
				//$FALL-THROUGH$
			case NOT_CONSUMED:
				return false;
			case CONSUMED:
				return true;
			}
			throw Utils.newUnmatchedISE(res);
		} catch (PlayerChangeLevelException e) {
			Global.errLog(Tags.GAME, "Seeing a player change level during a monster turn!");
			e.printStackTrace();
			return false;
		}
	}

	/**
	 * @param length
	 *            The bound on the returned path's size, or anything negative to
	 *            use a default value.
	 * @param measurement
	 *            The measurement to use, or null to default to chebyshev.
	 */
	List<Coord> findPathLarge(Level<?> level, Coord target, /* @Nullable */Integer length,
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

	List<Coord> findFleePath(Level<?> level, Coord fearSource) {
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

	List<Coord> findAttackPath(Level<?> level, Coord target, int preferredRange,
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
	/* FIXME CH Use Game::tryMove */
	/* @Nullable */ Coord findClosestWalkableToMoveTo(Level<?> level, Coord c, boolean deepWater) {
		final Queue<CoordAndDistance> candidates = new PriorityQueue<CoordAndDistance>(1,
				CoordAndDistance.COMP);
		final IMapCell[][] map = level.grid.map;
		final Coord mcoord = monster.toCoord();
		nextDir: for (Direction dir : Direction.OUTWARDS) {
			final Coord d = c.translate(dir);
			if (!DungeonUtility.inLevel(map, d))
				continue;
			final IMapCell mc = map[d.x][d.y];
			switch (mc.getMapCellKind()) {
			case WALL:
				continue;
			case CHASM:
				if (!monster.isFlying())
					continue;
				//$FALL-THROUGH$
			case FLOOR:
				if (dir.isDiagonal()
						&& level.grid.isDiagonalMoveStaticallyPossible(d.x, d.y, dir.opposite()) != null)
					continue;
				if (mc.getMapCellKind() == MapCellKind.FLOOR) {
					/* Further checks are needed */
					final Floor f = (Floor) mc;
					for (FloorAttribute fa : FloorAttribute.values()) {
						if (f.hasAttribute(fa)) {
							switch (fa) {
							case BARREL:
							case ON_FIRE:
							case ITEM:
							case TRAP:
								/* (TRAP) */
								continue nextDir;
							case DOOR:
								if (f.getDoor().requiresKey())
									continue nextDir;
								continue;
							}
						}
					}
					candidates.add(new CoordAndDistance(d, d.distance(mcoord)));
				}
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
		return candidates.isEmpty() ? null : candidates.remove().c;
	}

	boolean isHuntingTargetOnAnotherLevel() {
		final AI ai = monster.getAI();
		if (ai == null)
			return false;
		final AIState ais = ai.getState();
		if (ais == null)
			return false;
		switch (ais) {
		case GUARDING:
		case SLEEPING:
		case WANDERING:
			return false;
		case HUNTING:
			final IAnimate hunted = ai.getHunted();
			return hunted != null && monster.getLevel() != hunted.getLevel();
		}
		throw Utils.newUnmatchedISE(ais);
	}

	void doRandomMove() {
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
			switch (mc.getMapCellKind()) {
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

	AStarSearch getAStarSearch(Level<?> level) {
		return level.getAStarSearch(monster.getMonsterKind());
	}

	DijkstraMap getDijkstraMap(Level<?> level) {
		return level.getDijkstraMap(monster.getMonsterKind());
	}

	/**
	 * @param allowLevelChange
	 *            Useful when hunting a target that moved to the next level
	 */
	boolean canBeOn(int x, int y, boolean checkWalker, boolean allowLevelChange) {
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
		switch (mc.getMapCellKind()) {
		case CHASM:
			if (!monster.isFlying())
				return false;
			//$FALL-THROUGH$
		case FLOOR:
			final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) mc;
			return !checkWalker || cof.getWalker() == null;
		case WALL:
			if (allowLevelChange) {
				final IMapCell.Wall wall = (IMapCell.Wall) mc;
				switch (wall.getWallKind()) {
				case ALTAR:
				case BOOKSHELF:
				case CHEST:
				case FORGE:
				case ITEM_ON_RACK:
				case TORCH:
				case VANILLA:
					return false;
				case STAIR:
					return true;
				}
				throw Utils.newUnmatchedISE(wall.getWallKind());
			} else
				return false;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	void checkPathIsOnFloorsOnly(boolean wanderingOrHunting, List<Coord> path) {
		if (path == null)
			return;
		final Level<?> level = monster.getLevel();
		if (level == null)
			return;
		for (Coord c : path) {
			if (c == null)
				continue;
			final IMapCell mc = level.grid.map[c.x][c.y];
			switch (mc.getMapCellKind()) {
			case CHASM:
				Global.errLog(Tags.AI, (wanderingOrHunting ? "Wandering" : "Hunting")
						+ " coord is on a chasm for a walking monster: " + c + ": " + monster);
				continue;
			case FLOOR:
			case WALL:
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
	}

	/**
	 * If monster isn't flying and is on a chasm, make him fall *
	 * 
	 * @return Whether the monster fall
	 */
	private boolean handlePossibleFall() {
		final Level<?> level = monster.getLevel();
		if (level != null) {
			final Coord finalPosition = monster.toCoord();
			final IMapCell mc = level.grid.map[finalPosition.x][finalPosition.y];
			switch (mc.getMapCellKind()) {
			case CHASM:
				final MKind mk = monster.getMonsterKind();
				if (!mk.isFlying()) {
					/* Make him fall */
					game.moveResolutioner.makeMonsterFallToNextLevel(monster);
					return true;
				}
				return false;
			case FLOOR:
				return false;
			case WALL:
				assert false;
				return false;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		} else
			return false;
	}

	@Override
	public String toString() {
		return "Turn of " + monster;
	}

	private static final Direction[] EMPTY_DIRS = new Direction[0];
	private static final Direction[] THREE_DIRS = new Direction[3];

	/**
	 * @return The directions (by order of bestness) for {@code e} to go to
	 *         {@code next}.
	 */
	private static Direction[] getDirection(IAnimate e, Coord next) {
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

	private static int getRecoveryDistance() {
		return 8;
	}

	static class TargetAndDistance {
		final IAnimate target;
		final double distance;

		static final Comparator<TargetAndDistance> COMP = new Comparator<TargetAndDistance>() {
			@Override
			public int compare(TargetAndDistance o1, TargetAndDistance o2) {
				return Double.compare(o1.distance, o2.distance);
			}
		};

		TargetAndDistance(IAnimate target, double distance) {
			this.target = target;
			this.distance = distance;
		}
	}
}
