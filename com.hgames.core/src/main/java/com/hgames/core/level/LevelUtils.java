package com.hgames.core.level;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.PathChoosingMode;
import com.hgames.core.PathChoosingSolver;
import com.hgames.core.PathChoosingSolver.ThrowableOrSpellTarget;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.IMapCell.MapCellKind;
import com.hgames.core.gridelement.IMapCell.Wall;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.floor.Trap;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.pool.HPool;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.Union;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.item.Item;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Bresenham;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class LevelUtils {

	public static boolean inSameLevel(IAnimate a1, IAnimate a2) {
		return a1.getLevel() == a2.getLevel();
	}

	/**
	 * @param element
	 * @param distance
	 * @param visible
	 *            Whether the returned element must be visible from {@code element}.
	 * @return The closest interesting thing w.r.t {@code element}, that is within
	 *         {@code distance} and is {@code visible} (if set). Or {@code null} if
	 *         not found.
	 */
	public static /* @Nullable */ Coord findClosest(HPool pool, IAnimate element, int distance,
			PathChoosingSolver solver, boolean visible, boolean forPreview) {
		final Level<?, ?> level = element.getLevel();
		final PathChoosingSolver.ThrowableOrSpellTarget what = solver.getTargetKind();
		if (level == null) {
			Global.errLog(Tags.GAME, "Requesting closest " + what + " of " + element + ", but the latter has no Level");
			return null;
		}
		final boolean unstoppableBeam = solver.rayIsOnlyStoppedByWalls();
		final Team eTeam = element.getTeam();
		final Coord ecoord = element.toCoord();
		switch (what) {
		case NONE:
			return null;
		case ALLY:
		case ALLY_OR_ITSELF:
		case ENEMY: {
			final Union<Coord> targets;
			if (what == PathChoosingSolver.ThrowableOrSpellTarget.ENEMY)
				targets = level.getEnemiesOf(element.getTeam());
			else
				targets = level.getAlliesOf(element.getTeam(),
						what == PathChoosingSolver.ThrowableOrSpellTarget.ALLY_OR_ITSELF);
			double minDistance = Double.MAX_VALUE;
			Coord atMinDistance = null;
			for (Coord target : targets) {
				double local = target.distance(ecoord);
				if (visible
						&& (!hasLOS(level, element, target) || (what == PathChoosingSolver.ThrowableOrSpellTarget.ENEMY
								&& animateElementIsHidden(level, target))))
					continue;
				if (!unstoppableBeam) {
					/* Prefer unobstructed beams */
					for (Coord inPath : Bresenham.line2D_(ecoord, target)) {
						if (PathChoosingMode.isBeamBlocker(eTeam, level.getMapCellAt(inPath), forPreview, true))
							local += 128;
					}
				}
				if (local < minDistance) {
					minDistance = local;
					atMinDistance = target;
				}
			}
			if (atMinDistance == null)
				/* Not found */
				return null;
			if (level.grid.isInGrid(atMinDistance)) {
				final IMapCell sge = level.grid.map[atMinDistance.x][atMinDistance.y];
				switch (sge.getMapCellKind()) {
				case CHASM:
				case FLOOR:
					final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) sge;
					final IAnimate walker = stack.getWalker();
					if (walker != null)
						return walker.toCoord();
					Global.errLog(Tags.GAME, "There should be an animate element at " + atMinDistance.x + ","
							+ atMinDistance.y + ", but there's no one there.");
					return null;
				case WALL:
					Global.errLog(Tags.GAME, "There should be an animate element at " + atMinDistance.x + ","
							+ atMinDistance.y + ", but there's a wall there.");
					return null;
				}
				throw Utils.newUnmatchedISE(sge.getMapCellKind());
			} else {
				Global.errLog(Tags.GAME, "There should be an animate element at " + atMinDistance.x + ","
						+ atMinDistance.y + ", but it's Level-OOB.");
				return null;
			}
		}
		case BURIED: {
			final ArrayList<Coord> circle = pool.obtainALC();
			try {
				DungeonUtility.circle(element.getX(), element.getY(), distance, circle);
				final int bound = circle.size();
				double minDistance = Double.MAX_VALUE;
				IAnimate atMinDistance = null;
				for (int i = 0; i < bound; i++) {
					final Coord c = circle.get(i);
					if (!DungeonUtility.inLevel(level.grid.map, c))
						continue;
					final IMapCell mc = level.grid.map[c.x][c.y];
					switch (mc.getMapCellKind()) {
					case CHASM:
					case WALL:
						continue;
					case FLOOR:
						final IMapCell.Floor floor = (IMapCell.Floor) mc;
						if (floor.hasWalker())
							/* Cannot raise buried body here */
							continue;
						final IAnimate buried = floor.getBuried();
						if (buried != null) {
							assert buried.toCoord().equals(c);
							double local = c.distance(ecoord);
							if (!unstoppableBeam) {
								/* Prefer unobstructed beams */
								for (Coord inLine : Bresenham.line2D_(ecoord, c)) {
									if (PathChoosingMode.isBeamBlocker(eTeam, level.getMapCellAt(inLine), forPreview, true))
										local += 128;
								}
							}
							if (local < minDistance) {
								minDistance = local;
								atMinDistance = buried;
							}
						}
						continue;
					}
					throw Utils.newUnmatchedMapCellKind(mc);
				}
				return atMinDistance == null ? null : atMinDistance.toCoord();
			} finally {
				pool.freeALC(circle);
			}
		}
		case DESCRIPTIBLE:
		case WALL: {
			final boolean descriptible = what == ThrowableOrSpellTarget.DESCRIPTIBLE;
			final ArrayList<Coord> circle = pool.obtainALC();
			try {
				DungeonUtility.circle(element.getX(), element.getY(), distance, circle);
				final int bound = circle.size();
				double minDistance = Double.MAX_VALUE;
				Coord atMinDistance = null;
				for (int i = 0; i < bound; i++) {
					final Coord c = circle.get(i);
					if (!DungeonUtility.inLevel(level.grid.map, c))
						continue;
					if (visible && !hasLOS(level, element, c))
						continue;
					final IMapCell mc = level.grid.map[c.x][c.y];
					if ((descriptible && getToDescribe(mc) != null) || mc.getMapCellKind() == MapCellKind.WALL) {
						final double local = c.distance(ecoord);
						if (local < minDistance) {
							minDistance = local;
							atMinDistance = c;
						}
					}
				}
				return atMinDistance;
			} finally {
				pool.freeALC(circle);
			}
		}
		}
		throw Utils.newUnmatchedISE(what);
	}

	/**
	 * @param level
	 * @param viewer
	 * @param target
	 */
	public static boolean hasLOS(Level<?, ?> level, IAnimate viewer, Coord target) {
		assert level == viewer.getLevel();

		if (viewer.isPlayer())
			return level.getFovService().visibleByPlayersFOV(target);

		return viewer.toCoord().distance(target) <= viewer.getSightDistance()
				&& level.grid.calculateLOS(viewer, target);
	}

	public static boolean acceptsBarrel(IMapCell sge) {
		switch (sge.getMapCellKind()) {
		case FLOOR:
			final IMapCell.Floor stack = (IMapCell.Floor) sge;
			for (FloorAttribute fa : FloorAttribute.values()) {
				if (stack.hasAttribute(fa)) {
					switch (fa) {
					case BARREL: case DOOR:
						/* Doesn't accept barrel */
						return false;
					case DECAL: case ITEM: case PASSIVE_TRAP: case TRAP: case ON_FIRE:
						/* Accepts barrel */
						continue;
					}
				}
			}
			final FloorTerrain st = stack.getLiquidOrPlant();
			if (st == null) return true;
			switch (st.kind) {
			case HIGH_GRASS: case GRASS: case CHASM_NEIGHBOR:
				/* Accepts barrel */
				return true;
			case BENCH: case GRAVAS: case LAVA: case MUD: case SHALLOW_WATER: case TOMB: case DEEP_WATER:
				/* Doesn't accept barrel */
				return false;
			}
			throw Utils.newUnmatchedISE(st.kind);
		case CHASM:
			/* Barrel will fall to next level */
			return true;
		case WALL:
			return false;
		}
		throw Utils.newUnmatchedISE(sge.getMapCellKind());
	}

	public static boolean onMapCellKind(IAnimate animate, IMapCell.MapCellKind mck) {
		Level<?, ?> level = animate.getLevel();
		assert level != null;
		if (level == null) {
			Global.errLog(Tags.GAME, "Witnessing a Level less monster: " + animate);
			return false;
		}
		return level.grid.map[animate.getX()][animate.getY()].getMapCellKind() == mck;
	}

	public static boolean neighborTo(IAnimate animate, Direction[] dirs, /* @Nullable */ IMapCell.MapCellKind mck1,
			/* @Nullable */ IMapCell.MapCellKind mck2) {
		assert mck1 != null || mck2 != null : "useless call";
		final Level<?, ?> level = animate.getLevel();
		if (level == null) {
			Global.errLog(Tags.GAME, "Witnessing a Level less monster: " + animate);
			return false;
		}

		final int x = animate.getX();
		final int y = animate.getY();
		for (Direction d : dirs) {
			final int dx = x + d.deltaX;
			final int dy = y + d.deltaY;
			final IMapCell neighbor = level.getMapCellAt(dx, dy);
			if (neighbor == null)
				continue;
			final IMapCell.MapCellKind mc = neighbor.getMapCellKind();
			if (mck1 != null && mck1.equals(mc))
				return true;
			if (mck2 != null && mck2.equals(mc))
				return true;
		}
		return false;
	}

	// Code must be consistent with DescriptionSolver::createExplorePanel
	public static /* @Nullable */ Object getToDescribe(IMapCell mc) {
		switch (mc.getMapCellKind()) {
		case CHASM: {
			final IMapCell.Chasm chasm = (IMapCell.Chasm) mc;
			final IAnimate walker = chasm.getWalker();
			if (descriptible(walker))
				return walker;
			return null;
		}
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			final IAnimate walker = floor.getWalker();
			if (descriptible(walker))
				return walker;
			final Item item = floor.getItem();
			if (item != null)
				return item;
			final Trap trap = floor.getTrap();
			if (trap != null)
				// (TRAP)
				Global.errLog(Tags.DESCS, "No description for trap");
			return null;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			switch (wall.getWallKind()) {
			case ALTAR:
			case FORGE:
			case TEXT_NOTE:
			case STATUE:
				return wall;
			case BOOKSHELF:
			case CHEST:
			case ITEM_ON_RACK:
			case STAIR:
			case TORCH:
			case VANILLA:
				return null;
			}
			throw Utils.newUnmatchedISE(wall.getWallKind());
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/**
	 * @param ae
	 * @param d
	 *            The direction where {@code ae} is going
	 */
	static /* @Nullable */ List<Coord> pullOrPush(Level<?, ?> level, IAnimate ae, Direction d) {
		final List<Coord> result = pullOrPush0(level, ae, d);
		if (Global.DEBUG && result != null && !result.isEmpty()) {
			final Coord first = result.get(0);
			final Coord aec = ae.toCoord();
			final boolean push = first.equals(aec.translate(d));
			final boolean pull = first.equals(aec.translate(d.opposite()));
			assert push || pull;
			assert !(push && pull);
			final int howMany = result.size();
			Global.log(Tags.GAME, (push ? "Pushing" : "Pulling") + " " + howMany + " barrel" + Utils.plural(howMany),
					false);
		}
		return result;
	}

	static boolean allMonstersOnFloorsOrChasms(Level<?, ?> level, Collection<IAnimate> monsters) {
		for (IAnimate monster : monsters) {
			final Level<?, ?> mlevel = monster.getLevel();
			if (mlevel != level) {
				Global.errLog(Tags.GAME,
						monster + " is found in level " + (level == null ? "null" : String.valueOf(level.getIdentifier()))
								+ ", but it believes being in level "
								+ (mlevel == null ? "null" : String.valueOf(mlevel.getIdentifier())));
				return false;
			}
			final Coord c = monster.toCoord();
			if (!DungeonUtility.inLevel(level.grid.map, c)) {
				Global.errLog(Tags.GAME,
						monster + " is at an invalid coordinate in level " + level.getIdentifier() + ": " + c.x + "," + c.y);
				return false;
			}
			final IMapCell mc = level.grid.map[c.x][c.y];
			switch (mc.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				continue;
			case WALL:
				Global.errLog(Tags.GAME, monster + " is on a " + ((IMapCell.Wall) mc).getWallKind() + "!");
				return false;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
		return true;
	}

	/**
	 * @param level
	 * @param pool
	 * @param actual0
	 *            {@code Level.monsters}
	 * @param actual1
	 *            {@code Level.teamToCoords}
	 */
	static <T> boolean cachesAreCorrect(Level<?, T> level, /* Nullable */ HPool pool, Set<IAnimate> actual0,
			Map<Team, ? extends Set<Coord>> actual1) {
		final int width = level.grid.map.length;
		final int height = width == 0 ? 0 : level.grid.map[0].length;

		final HashSet<IAnimate> monsters = pool == null ? new HashSet<IAnimate>() : pool.obtainSAE();
		try {
			final EnumMap<Team, HashSet<Coord>> teamToCoords = new EnumMap<Team, HashSet<Coord>>(Team.class);

			for (int x = 0; x < width; x++) {
				for (int y = 0; y < height; y++) {
					final IMapCell sge = level.grid.map[x][y];
					switch (sge.getMapCellKind()) {
					case CHASM:
					case FLOOR:
						final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) sge;
						cachesAreCorrect0(stack.getWalker(), monsters, teamToCoords);
						continue;
					case WALL:
						continue;
					}
					throw Utils.newUnmatchedISE(sge.getMapCellKind());
				}
			}

			if (monsters.containsAll(actual0)) {
				if (!actual0.containsAll(monsters)) {
					Global.errLog(Tags.GAME, "Level#monsters (actual0) misses some elements");
					for (IAnimate monster : monsters) {
						if (!actual0.contains(monster)) {
							Global.errLog(Tags.GAME, "It doesn't contain " + monster + ", whereas it should.");
						}
					}
					return false;
				}
			} else {
				Global.errLog(Tags.GAME, "Level#monsters (actual0) is too big");
				for (IAnimate in0 : actual0) {
					if (!monsters.contains(in0))
						Global.errLog(Tags.GAME, "It contains " + in0 + ", which isn't in the level");
				}
				return false;
			}

			for (Team t : Team.values()) {
				/* 'expected' is the set we recomputed */
				Set<Coord> expected = teamToCoords.get(t);
				// for null and empty set to equivalent
				if (expected == null)
					expected = Collections.<Coord>emptySet();
				/* The set coming from Level#teamToCoords */
				Set<Coord> actual = actual1.get(t);
				if (actual == null)
					actual = Collections.<Coord>emptySet();
				if (expected.containsAll(actual)) {
					if (!actual.containsAll(expected)) {
						Global.errLog(Tags.GAME, "Level#teamToCoords' image misses some elements for team " + t);
						for (Coord e : expected) {
							if (!actual.contains(e)) {
								Global.errLog(Tags.GAME,
										"Stored set (teamToCoords) doesn't contain " + e + " whereas it should");
								final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) level.getMapCellAt(e);
								Global.errLog(Tags.GAME, "This cell (" + stack + ") contains: " + stack.getWalker());
							}
						}
						return false;
					}
				} else {
					boolean realProblem = false;
					for (Coord inActual : actual) {
						if (!expected.contains(inActual)) {
							final IMapCell ic = level.grid.map[inActual.x][inActual.y];
							switch (ic.getMapCellKind()) {
							case CHASM:
							case FLOOR:
								final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) ic;
								/*
								 * Handle that 'cachesAreCorrect0' only put monsters, not players.
								 */
								if (cof.getWalker() == null || !cof.getWalker().isPlayer())
									realProblem = true;
								break;
							case WALL:
								break;
							}
						}
						if (realProblem) {
							Global.errLog(Tags.GAME, "Level#teamToCoords' image is too large for team " + t);
							Global.errLog(Tags.GAME, "Level#teamToCoords contains " + inActual.x + "," + inActual.y
									+ " but there's no monster there");
							return false;
						}
					}
				}
			}

			return true;
		} finally {
			if (pool != null)
				pool.freeSAE(monsters);
		}
	}

	static <T> boolean statuesAreCorrect(Level<?, T> level) {
		final int width = level.getWidth();
		final int height = level.getHeight();
		boolean result = true;
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				final Coord coord = Coord.get(x, y);
				final IMapCell mc = level.getMapCellAt(coord);
				if (mc == null) {
					result = false;
					continue;
				}
				switch (mc.getMapCellKind()) {
				case CHASM:
				case FLOOR:
					continue;
				case WALL:
					final Wall wall = (Wall) mc;
					switch (wall.getWallKind()) {
					case STATUE:
						final Statue statue = (Statue) wall;
						final Coord sc = statue.toCoord();
						if (!coord.equals(sc)) {
							Global.errLog(Tags.GAME, "Statue at " + coord + " has an invalid position: " + sc);
							result = false;
						}
						final Level<?, ?> sl = statue.getAnimate().getLevel();
						if (sl != level) {
							Global.errLog(Tags.GAME,
									"Statue at " + coord + " has an invalid level: " + sl + ". Expected: " + level);
							result = false;
						}
						continue;
					case ALTAR:
					case BOOKSHELF:
					case CHEST:
					case FORGE:
					case ITEM_ON_RACK:
					case STAIR:
					case TEXT_NOTE:
					case TORCH:
					case VANILLA:
						continue;
					}
					throw Exceptions.newUnmatchedISE(wall.getWallKind());
				}
				throw Utils.newUnmatchedMapCellKind(mc);
			}
		}
		return result;
	}

	/**
	 * @param ae
	 * @param d
	 *            The direction where {@code ae} is going
	 * @return The barrels pulled or pushed, if any
	 */
	private static/* @Nullable */ List<Coord> pullOrPush0(Level<?, ?> level, IAnimate ae, Direction d) {
		/* Push has priority over pull, hence starting with push */
		final Coord aec = ae.toCoord();
		List<Coord> result = barrelsToPullOrPush(level, d, aec, false);
		if (result != null && !result.isEmpty()) {
			/*
			 * It's a push, the cell behind the barrels must allow to push the barrels
			 */
			final Coord last = result.get(result.size() - 1);
			final Coord afterLast = last.translate(d);
			if (!DungeonUtility.inLevel(level.grid.map, afterLast))
				return null;
			if (acceptsBarrel(level.grid.map[afterLast.x][afterLast.y]))
				return result;
		}
		result = barrelsToPullOrPush(level, d.opposite(), aec, true);
		if (result == null || result.isEmpty())
			return null;
		else {
			/* Pulling, we need to check the cell where 'aec' is. */
			return acceptsBarrel(level.grid.map[aec.x][aec.y]) ? result : null;
		}
	}

	/**
	 * @param dir
	 * @param c
	 * @param pullOrPush
	 *            Whether it's a pull or push.
	 * @return The barrels to the {@code dir} of {@code c} or {@code null} if none.
	 */
	private static /* @Nullable */ List<Coord> barrelsToPullOrPush(Level<?, ?> level, Direction dir, Coord c,
			boolean pullOrPush) {
		List<Coord> result = null;
		Coord next = c;
		loop: while (true) {
			next = next.translate(dir);
			if (!DungeonUtility.inLevel(level.grid.map, next))
				break;
			final IMapCell sge = level.grid.map[next.x][next.y];
			switch (sge.getMapCellKind()) {
			case FLOOR:
				final IMapCell.Floor stack = (IMapCell.Floor) sge;
				if (stack.hasAttribute(FloorAttribute.BARREL)) {
					if (result == null)
						result = new LinkedList<Coord>();
					result.add(next);
					if (pullOrPush && result.size() == 1)
						/* Cannot pull more than one barrel */
						break loop;
					continue loop;
				} else
					break loop;
			case CHASM:
			case WALL:
				break loop;
			}
			throw Utils.newUnmatchedISE(sge.getMapCellKind());
		}
		return result;
	}

	private static boolean animateElementIsHidden(Level<?, ?> level, Coord c) {
		final IMapCell sge = level.grid.map[c.x][c.y];
		switch (sge.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) sge;
			final IAnimate walker = cof.getWalker();
			final boolean wninja = walker != null && Animates.isHidden(walker);
			return wninja;
		case WALL:
			assert false;
			return false;
		}
		throw Utils.newUnmatchedISE(sge.getMapCellKind());
	}

	private static boolean descriptible(IAnimate walker) {
		return walker != null && !walker.isPlayer();
	}

	private static void cachesAreCorrect0(IAnimate walker, Set<IAnimate> monsters,
			EnumMap<Team, HashSet<Coord>> teamToCoords) {
		if (walker == null || walker.isDead())
			return;
		if (!walker.isPlayer())
			monsters.add(walker);
		final Team t = walker.getTeam();
		HashSet<Coord> set = teamToCoords.get(t);
		if (set == null) {
			set = new HashSet<Coord>();
			teamToCoords.put(t, set);
		}
		set.add(walker.toCoord());
	}

}
