package com.hgames.shared.scheduling;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

import com.hgames.lib.collection.Unions;
import com.hgames.shared.Coords;
import com.hgames.shared.Directions;
import com.hgames.shared.Game;
import com.hgames.shared.Game.PlayerChangeLevelException;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.TryMoveResult;
import com.hgames.shared.Utils;
import com.hgames.shared.attack.ISpell;
import com.hgames.shared.attack.ISpell.SpellKind;
import com.hgames.shared.attack.ISpellSolver;
import com.hgames.shared.attack.SpellSolver;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IAnimate.Attributes;
import com.hgames.shared.gridelement.IMapCell;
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
public class MonsterTurnEvent<T> extends TurnEvent<T> {

	private boolean unschedule = false;

	private static boolean debug = false;

	private static final long serialVersionUID = -6172926692433671861L;

	public MonsterTurnEvent(Game<T> game, IAnimate monster) {
		super(game, monster);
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
			Global.infoLog(Tags.GAME, "Unscheduling " + this);
			return null;
		} else
			return animate.isDead() ? null : duplicate();
	}

	@Override
	public void run() {
		final long start = debug ? System.currentTimeMillis() : 0;

		/*
		 * Can happen if monster was put on a chasm by something else (for
		 * example by being pushed by a weapon of force)
		 */
		if (handlePossibleFall())
			return;

		run0();

		handlePossibleFall();

		final long end = debug ? System.currentTimeMillis() : 0;
		final long duration = end - start;
		if (10 < duration)
			System.out.println(animate.toString() + " played in " + duration + "ms");
	}

	private void run0() {
		// if (Global.DEBUG)
		// Global.log(Tags.GAME, "Turn of " + monster);

		if (animate.isDead())
			/* Monster was killed since its last turn */
			return;

		final Level<?> level = animate.getLevel();
		if (level == null)
			return;

		/*
		 * We tick the monster's turn before its turn, like players (see
		 * Game#prePlayerTurn)
		 */
		final boolean change = IAnimate.Util.tickTurn(animate);
		if (change) {
			game.requestRendering();
			if (animate.isDead()) {
				/* Make Level invariants hold asap */
				level.remove(animate, true, null, false);
				/* Required to make the monster disappear */
				game.putMapsForPlayers(true);
				game.writeInInfoPanel(game.getGlobal().messages.theFooDiesOfPoisoning(animate), null);
				return;
			}
		}

		if (IAnimate.Util.isParalyzed(animate))
			/* Easy */
			return;

		final AI mas = animate.getAI();

		switch (animate.getTeam()) {
		case PLAYER:
			assert false;
			break;
		case PLAYER_ALLIES:
			Allies.run(this);
			return;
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
				if (hunted == null) {
					/* Continue guarding */
					final boolean tooMuchFrustrated = Guarding.tryGuarding(this, mas);
					if (tooMuchFrustrated) {
						/* Stop guarding */
						mas.setWandering(null);
					}
				} else {
					if (!Guarding.tryHuntingWhenGuarding(this, hunted))
						/* Looks like I should guard after all */
						Guarding.tryGuarding(this, mas);
					/* else I hunted */
				}
			}
			return;
		}
		case HUNTING: {
			if (animate.getTeam() == Team.NEUTRAL) {
				Global.errLog(Tags.AI, "A neutral monster is hunting. Recovering..");
				Wandering.startWander(this, level);
			} else
				Hunting.tryHunting(this, mas);
			return;
		}
		case WANDERING: {
			final boolean neutral = animate.getTeam() == Team.NEUTRAL;
			final IAnimate hunted = neutral ? null : Hunting.chooseFreshHuntingTarget(this, level);
			if (hunted == null) {
				/* Let's see if this monster could guard something */
				final Coord g = neutral ? null : Guarding.chooseFreshGuardingTarget(this, level);
				if (g == null) {
					/* Cannot hunt, cannot guard; let's keep wandering */
					final Coord target = mas.getPathEnd();
					if (target == null || animate.isAt(target))
						/*
						 * Monster has no target, or reached its existing
						 * target. Choose a new one.
						 */
						Wandering.startWander(this, level);
					else
						Wandering.tryWander(this, level, true);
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
		return new MonsterTurnEvent<T>(game, animate);
	}

	IAnimate getMonster() {
		return animate;
	}

	/**
	 * @return Whether frustration must be increased.
	 */
	boolean followPath(Level<?> level, AI mas, boolean rec) {
		final Coord start = animate.toCoord();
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

		final Direction[] ds = getDirection(animate, next);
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
		final AI mas = animate.getAI();
		/*
		 * We do not need to check whether diagonal movements are possible,
		 * because if a diagonal move isn't possible, 'getDirection' returns the
		 * alternatives.
		 */
		for (Direction d : getDirection(animate, next)) {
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
		if (animate.getLevel() != target.getLevel())
			return false;

		final Attributes attrs = animate.getAttributes();
		if (attrs == null || attrs.spellBook == null)
			return false;
		for (ISpell spell : stable
				.getRandomStartIterable(new ArrayList<ISpell>(attrs.spellBook.getSpells()))) {
			final ISpellSolver<T> isa = new SpellSolver<T>(game, animate, target, spell, null);
			isa.solve();
			if (isa.wasCast()) {
				final SpellKind sk = spell.getSpellKind();
				if (sk == SpellKind.TELEPORTATION)
					castTeleportation();
				game.resolve(isa, true);
				return true;
			}
		}
		return false;
	}

	boolean tryMove(Direction d) {
		if (!canBeOn(animate.getX() + d.deltaX, animate.getY() + d.deltaY, false,
				isHuntingTargetOnAnotherLevel()))
			/* Do not fall into a chasm if not flying */
			return false;
		TryMoveResult res;
		try {
			res = game.tryMove(animate, d, null, false);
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
		final DijkstraMap dijkstraMap = getDijkstraMap(animate, level);
		final Team team = animate.getTeam();
		final HPool pool = game.getGlobal().pool;
		final HashSet<Coord> impassable = pool.obtainSC();
		final HashSet<Coord> onlyPassable = pool.obtainSC();
		try {
			Unions.pourInto(level.getEnemiesOf(pool, team), impassable);
			Unions.pourInto(level.getAlliesOf(pool, team, true), onlyPassable);
			final DijkstraMap.Measurement save = dijkstraMap.measurement;
			if (measurement != null)
				dijkstraMap.measurement = measurement;
			if (!DungeonUtility.inLevel(dijkstraMap.physicalMap, target.x, target.y)) {
				// FIXME CH Should be an assert. Breaks when monsters take
				// stairs.
				Global.errLog(Tags.AI,
						"Invalid target: " + target.x + "," + target.y + " in physicalMap of size "
								+ dijkstraMap.physicalMap.length + "," + dijkstraMap.physicalMap[0].length);
				return Collections.<Coord> emptyList();
			}
			long begin = 0;
			if (debug)
				begin = System.currentTimeMillis();
			final List<Coord> path = dijkstraMap.findPathLarge(1, length == null ? 16 : length, impassable,
					onlyPassable, animate.toCoord(), target);
			if (debug) {
				long duration = System.currentTimeMillis() - begin;
				if (10 < duration)
					Global.infoLog(Tags.AI, "Found large path in " + duration + "ms (from "
							+ animate.toCoord() + " to " + target + ")");
			}
			/* Restore */
			dijkstraMap.measurement = save;
			return path;
		} finally {
			pool.freeSC(impassable);
			pool.freeSC(onlyPassable);
		}
	}

	public static /* @Nullable */ List<Coord> findFleePath(HPool pool, IAnimate animate, Coord fearSource) {
		final Level<?> level = animate.getLevel();
		if (level == null)
			return null;
		final DijkstraMap dijkstraMap = getDijkstraMap(animate, level);
		final Team team = animate.getTeam();
		final HashSet<Coord> impassable = pool.obtainSC();
		final HashSet<Coord> onlyPassable = pool.obtainSC();
		try {
			Unions.pourInto(level.getEnemiesOf(pool, team), impassable);
			Unions.pourInto(level.getAlliesOf(pool, team, true), onlyPassable);
			final List<Coord> path = dijkstraMap.findFleePathLarge(1, 8, 1.2, impassable, onlyPassable,
					animate.toCoord(), fearSource);
			return path;
		} finally {
			pool.freeSC(impassable);
			pool.freeSC(onlyPassable);
		}
	}

	List<Coord> findAttackPath(Level<?> level, Coord target, int preferredRange,
			/* @Nullable */ Integer length) {
		final DijkstraMap dMap = getDijkstraMap(animate, level);
		final Team team = animate.getTeam();
		assert target != null;
		final HPool pool = game.getGlobal().pool;
		final HashSet<Coord> impassable = pool.obtainSC();
		final HashSet<Coord> onlyPassable = pool.obtainSC();
		try {
			Unions.pourInto(level.getEnemiesOf(pool, team), impassable);
			Unions.pourInto(level.getAlliesOf(pool, team, true), onlyPassable);
			long begin = 0;
			if (debug)
				begin = System.currentTimeMillis();
			final List<Coord> path = dMap.findAttackPath(
					(int) Math.round(animate.getRace().getSightDistance()), preferredRange, (LOS) null,
					impassable, onlyPassable, animate.toCoord(), target);
			if (debug) {
				long duration = System.currentTimeMillis() - begin;
				Global.infoLog(Tags.AI, "Found attack path in " + duration + "ms");
			}
			if (Global.DEBUG && !animate.isFlying())
				checkPathIsOnFloorsOnly(false, path);
			return path;
		} finally {
			pool.freeSC(impassable);
			pool.freeSC(onlyPassable);
		}
	}

			/**
			 * @param level
			 *            The level to which {@code c} belongs.
			 * @param c
			 *            Some coordinate, that may be unwalkable (stair).
			 * @param deepWater
			 *            Whether deep water is acceptable
			 * @return A coordinate adjacent to {@code c}, that can be walked
			 *         on, and from which it is possible to move to {@code c}.
			 *         The closest to the monster is being returned.
			 */
			/* @Nullable */ Coord findClosestWalkableToMoveTo(Level<?> level, Coord c, boolean deepWater) {
		for (Direction d : Direction.OUTWARDS) {
			try {
				switch (game.tryMove(animate, d, null, true)) {
				case CONSUMED:
				case UNSCHEDULE_ME:
					/* Not sure about this last one */
					return c.translate(d);
				case NOT_CONSUMED:
					continue;
				}
			} catch (PlayerChangeLevelException e) {
				Global.errLog(Tags.GAME, "Monster should not trigger "
						+ PlayerChangeLevelException.class.getSimpleName() + " exception");
				continue;
			}
		}
		return null;
	}

	boolean isHuntingTargetOnAnotherLevel() {
		final AI ai = animate.getAI();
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
			return hunted != null && animate.getLevel() != hunted.getLevel();
		}
		throw Utils.newUnmatchedISE(ais);
	}

	void doRandomMove() {
		final Level<?> l = animate.getLevel();
		if (l == null)
			return;

		final IMapCell[][] map = l.grid.map;
		final Coord base = animate.toCoord();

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
				if (!animate.isFlying())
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
		return level.getAStarSearch(animate.getMonsterKind());
	}

	static DijkstraMap getDijkstraMap(IAnimate animate, Level<?> level) {
		return level.getDijkstraMap(animate.getMonsterKind());
	}

	/**
	 * @param allowLevelChange
	 *            Useful when hunting a target that moved to the next level
	 */
	boolean canBeOn(int x, int y, boolean checkWalker, boolean allowLevelChange) {
		final Level<?> level = animate.getLevel();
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
			if (!animate.isFlying())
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
		final Level<?> level = animate.getLevel();
		if (level == null)
			return;
		for (Coord c : path) {
			if (c == null)
				continue;
			final IMapCell mc = level.grid.map[c.x][c.y];
			switch (mc.getMapCellKind()) {
			case CHASM:
				Global.errLog(Tags.AI, (wanderingOrHunting ? "Wandering" : "Hunting")
						+ " coord is on a chasm for a walking monster: " + c + ": " + animate);
				continue;
			case FLOOR:
			case WALL:
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
	}

	void castTeleportation() {
		unschedule = true;
	}

	Direction findFleeDirection(IAnimate fledFrom) {
		if (fledFrom == null)
			/* Should not happen */
			return Direction.NONE;
		else
			return Direction.toGoTo(fledFrom.toCoord(), animate.toCoord());
	}

	/**
	 * If monster isn't flying and is on a chasm, make him fall *
	 * 
	 * @return Whether the monster fall
	 */
	private boolean handlePossibleFall() {
		final Level<?> level = animate.getLevel();
		if (level != null) {
			final Coord finalPosition = animate.toCoord();
			final IMapCell mc = level.grid.map[finalPosition.x][finalPosition.y];
			switch (mc.getMapCellKind()) {
			case CHASM:
				final MKind mk = animate.getMonsterKind();
				if (!mk.isFlying()) {
					/* Make him fall */
					game.moveResolutioner.makeMonsterFallToNextLevel(animate);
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
		return "Turn of " + animate;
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

	/**
	 * @author smelC
	 */
	public static class TargetAndDistance {

		public /* @Nullable */ IAnimate target;
		public double distance;

		static final Comparator<TargetAndDistance> COMP = new Comparator<TargetAndDistance>() {
			@Override
			public int compare(TargetAndDistance o1, TargetAndDistance o2) {
				return Double.compare(o1.distance, o2.distance);
			}
		};

		public TargetAndDistance(/* @Nullable */ IAnimate target, double distance) {
			this.target = target;
			this.distance = distance;
		}
	}
}
