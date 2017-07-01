package com.hgames.core.dm.ai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import com.hgames.core.dm.Coords;
import com.hgames.core.dm.Directions;
import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.TryMoveResult;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.attack.ISpellSolver;
import com.hgames.core.dm.attack.SpellSolver;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.game.Game.PlayerChangeLevelException;
import com.hgames.core.dm.gridelement.Attributes;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.gridelement.IMapCell.MapCellKind;
import com.hgames.core.dm.gridelement.floor.FloorTerrain;
import com.hgames.core.dm.item.spell.Spell;
import com.hgames.core.dm.item.spell.Spell.SpellKind;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.level.LevelUtils;
import com.hgames.core.dm.monster.AI;
import com.hgames.core.dm.monster.AI.AIState;
import com.hgames.core.dm.pool.HPool;
import com.hgames.core.dm.team.Team;
import com.hgames.lib.choice.DoublePriorityCell;
import com.hgames.lib.collection.Unions;
import com.hgames.rhogue.ai.SkeletalAI;
import com.hgames.rhogue.level.ILevel;

import squidpony.squidai.DijkstraMap;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.LOS;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 * 
 * @param <T>
 *            The type of colors
 */
public abstract class AIForAll<T> extends SkeletalAI<IAnimate> {

	protected final Game<T> game;

	private boolean unschedule = false;

	private static final DoublePriorityCell<Coord> DPCELL = DoublePriorityCell.createEmpty();

	protected static boolean debug = false;

	protected AIForAll(IAnimate animate, Game<T> game) {
		super(animate);
		this.game = game;
	}

	public abstract void run();

	public boolean getUnschedule() {
		return unschedule;
	}

	public AStarSearch getAStarSearch(Level<?> level) {
		return level.getMapService().getAStarSearch(animate.getMonsterKind());
	}

	/**
	 * @param length
	 *            The bound on the returned path's size, or anything negative to
	 *            use a default value.
	 * @param measurement
	 *            The measurement to use, or null to default to chebyshev.
	 */
	public List<Coord> findPathLarge(Level<?> level, Coord target, /* @Nullable */int length,
			/* @Nullable */ DijkstraMap.Measurement measurement) {
		assert level != null;
		final DijkstraMap dijkstraMap = getDijkstraMap(animate, level);
		final Team team = animate.getTeam();
		final HPool pool = game.getGlobal().pool;
		final HashSet<Coord> impassable = pool.obtainSC();
		final HashSet<Coord> onlyPassable = pool.obtainSC();
		try {
			Unions.pourInto(level.getEnemiesOf(team), impassable);
			Unions.pourInto(level.getAlliesOf(team, true), onlyPassable);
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
			final List<Coord> path = dijkstraMap.findPathLarge(1, length < 0 ? 16 : length, impassable,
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

	/**
	 * @param next
	 * @param pollPath
	 * @return Whether frustration must be increased.
	 */
	public boolean goToOrHit(Coord next, boolean pollPath) {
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

	public boolean tooMuchFrustrated() {
		final AI ai = animate.getAI();
		return ai.tooMuchFrustrated(animate);
	}

	Game<T> getGame() {
		return game;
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
		for (Spell spell : stable.getRandomStartIterable(new ArrayList<Spell>(attrs.spellBook.getSpells()))) {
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
			final List<Coord> path = findPathLarge(level, next, -1, null);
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
	 * @param d
	 * @return Whether the move was a success.
	 */
	boolean tryMove(Direction d) {
		if (!canBeOn(animate.getX() + d.deltaX, animate.getY() + d.deltaY, false,
				isHuntingTargetOnAnotherLevel() || isFollowingPlayerToAnotherLevel()))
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
			game.enqueueChangeLevelRunnable(e.addPlayer);
			return true;
		}
	}

			/**
			 * @param level
			 *            The level to which {@code c} belongs.
			 * @param c
			 *            Some coordinate, that may be unwalkable (stair).
			 * @return A coordinate adjacent to {@code c}, that can be walked
			 *         on, and from which it is possible to move to {@code c}.
			 *         The closest to the monster is being returned.
			 */
			/* @Nullable */ Coord findClosestWalkableToMoveTo(Level<?> level, Coord c, boolean checkWalker) {
		final Coord ac = animate.toCoord();
		DPCELL.clear();
		for (Direction d : Direction.OUTWARDS) {
			final Coord neighbor = c.translate(d);
			final IMapCell mc = level.getMapCellAt(neighbor);
			if (mc == null || !canBeOn(neighbor.x, neighbor.y, checkWalker, true))
				continue;
			DPCELL.union(neighbor, neighbor.distance(ac));
		}
		return DPCELL.get();
	}

	List<Coord> findAttackPath(Level<?> level, Coord target, int preferredRange,
			/* @Nullable */ @SuppressWarnings("unused") Integer length) {
		final DijkstraMap dMap = getDijkstraMap(animate, level);
		final Team team = animate.getTeam();
		assert target != null;
		final HPool pool = game.getGlobal().pool;
		final HashSet<Coord> impassable = pool.obtainSC();
		final HashSet<Coord> onlyPassable = pool.obtainSC();
		try {
			Unions.pourInto(level.getEnemiesOf(team), impassable);
			Unions.pourInto(level.getAlliesOf(team, true), onlyPassable);
			long begin = 0;
			if (debug)
				begin = System.currentTimeMillis();
			final List<Coord> path = dMap.findAttackPath((int) Math.round(animate.getSightDistance()),
					preferredRange, (LOS) null, impassable, onlyPassable, animate.toCoord(), target);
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

	Direction findFleeDirection(IAnimate fledFrom) {
		if (fledFrom == null)
			/* Should not happen */
			return Direction.NONE;
		else
			return Direction.toGoTo(fledFrom.toCoord(), animate.toCoord());
	}

			/* @Nullable */ List<Coord> findPathToStair(Level<?> level, Coord stairToTake) {
		/* Not using A*, because stairs aren't walkable. */
		final Coord dest = findClosestWalkableToMoveTo(level, stairToTake, false);
		if (dest == null)
			return null;
		final List<Coord> path = findPathLarge(level, dest, (level.getWidth() + level.getHeight()) / 2, null);
		if (path == null)
			return null;
		if (path.isEmpty() && !animate.toCoord().isAdjacent(stairToTake))
			return null;
		/* Because the stair cannot be walked on */
		assert path.isEmpty() || !path.get(path.size() - 1).equals(stairToTake);
		path.add(stairToTake);
		return path;
	}

	void doRandomMove() {
		final ILevel<IMapCell> level = animate.getLevel();
		if (level == null)
			return;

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
			final IMapCell mc = level.getMapCellAt(x, y);
			if (mc == null)
				continue;
			switch (mc.getMapCellKind()) {
			case WALL:
				continue;
			case CHASM:
				if (!animate.isFlying())
					continue;
				//$FALL-THROUGH$
			case FLOOR:
				final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) mc;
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

	void castTeleportation() {
		unschedule = true;
	}

	/**
	 * @param allowLevelChange
	 *            Useful when hunting a target that moved to the next level
	 */
	boolean canBeOn(int x, int y, boolean checkWalker, boolean allowLevelChange) {
		final ILevel<IMapCell> level = animate.getLevel();
		if (level == null)
			return false;
		final IMapCell mc = level.getMapCellAt(x, y);
		if (mc == null)
			return false;
		switch (mc.getMapCellKind()) {
		case CHASM:
			if (!animate.isFlying())
				return false;
			//$FALL-THROUGH$
		case FLOOR:
			final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) mc;
			if (checkWalker && cof.getWalker() != null)
				return false;
			if (cof.getMapCellKind() == MapCellKind.FLOOR) {
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				final FloorTerrain terrain = floor.getLiquidOrPlant();
				if (terrain != null) {
					switch (terrain.kind) {
					case LAVA:
						return false;
					case DEEP_WATER:
						if (!animate.getMonsterKind().isWaterborn())
							return false;
						//$FALL-THROUGH$
					case BENCH:
					case CHASM_NEIGHBOR:
					case GRASS:
					case GRAVAS:
					case HIGH_GRASS:
					case MUD:
					case SHALLOW_WATER:
					case TOMB:
						break;
					}
				}
			}
			return true;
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
		final ILevel<IMapCell> level = animate.getLevel();
		if (level == null)
			return;
		for (Coord c : path) {
			if (c == null)
				continue;
			final IMapCell mc = level.getMapCellAt(c.x, c.y);
			if (mc == null)
				continue;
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

	protected boolean isHuntingTargetOnAnotherLevel() {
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

	private boolean isFollowingPlayerToAnotherLevel() {
		switch (animate.getTeam()) {
		case MONSTERS:
		case NEUTRAL:
		case PLAYER:
			return false;
		case PLAYER_ALLIES:
			final AI ai = animate.getAI();
			final AIState state = ai.getState();
			switch (state) {
			case GUARDING:
			case HUNTING:
			case SLEEPING:
				return false;
			case WANDERING:
				final Coord end = ai.getPathEnd();
				if (end == null)
					return false;
				final ILevel<?> level = animate.getLevel();
				return level.getExits().contains(end);
			}
			return false;
		}
		throw Utils.newUnmatchedISE(animate.getTeam());
	}

	@Override
	public boolean hasLOS(IAnimate a1, IAnimate a2) {
		final Level<?> level = a1.getLevel();
		if (level == null || level != a2.getLevel())
			return false;
		return LevelUtils.hasLOS(level, a1, a2.toCoord());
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
			Unions.pourInto(level.getEnemiesOf(team), impassable);
			Unions.pourInto(level.getAlliesOf(team, true), onlyPassable);
			final List<Coord> path = dijkstraMap.findFleePathLarge(1, 8, 1.2, impassable, onlyPassable,
					animate.toCoord(), fearSource);
			return path;
		} finally {
			pool.freeSC(impassable);
			pool.freeSC(onlyPassable);
		}
	}

	static DijkstraMap getDijkstraMap(IAnimate animate, Level<?> level) {
		return level.getMapService().getDijkstraMap(animate.getMonsterKind());
	}

	private static int getRecoveryDistance() {
		return 8;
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
}
