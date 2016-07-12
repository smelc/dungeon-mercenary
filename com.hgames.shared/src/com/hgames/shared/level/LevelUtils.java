package com.hgames.shared.level;

import java.util.EnumMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class LevelUtils {

	/**
	 * @param element
	 * @param distance
	 * @param visible
	 *            Whether the returned element must be visible from
	 *            {@code element}.
	 * @return The closest enemy of {@code element}, that is within
	 *         {@code distance} and is {@code visible} (if set). Or {@code null}
	 *         if not found.
	 */
	public static IAnimateElement findClosestEnemy(IAnimateElement element, int distance, boolean visible) {
		final Level<?> level = element.getLevel();
		if (level == null) {
			Global.errLog(Tags.GAME, "Requesting closest enemy of " + element + ", but it has no Level");
			return null;
		}
		final Coord ecoord = element.toCoord();
		final Set<Coord> enemies = level.getEnemiesOf(element.getTeam());
		double minDistance = Double.MAX_VALUE;
		Coord atMinDistance = null;
		for (Coord enemy : enemies) {
			final double local = enemy.distance(ecoord);
			if (visible && (!hasLOS(level, element, enemy) || animateElementIsHidden(level, enemy)))
				continue;
			if (local < minDistance) {
				minDistance = local;
				atMinDistance = enemy;
			}
		}
		if (atMinDistance == null)
			/* Not found */
			return null;
		else {
			if (level.grid.isInGrid(atMinDistance)) {
				final IStackedGridElements sge = level.grid.map[atMinDistance.x][atMinDistance.y];
				switch (sge.getKind()) {
				case STACKABLE:
					final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
					final IAnimateElement rider = stack.getRider();
					if (rider != null)
						return rider;
					final IAnimateElement walker = stack.getWalker();
					if (walker != null)
						return walker;
					Global.errLog(Tags.GAME, "There should be an animate element at " + atMinDistance.x + ","
							+ atMinDistance.y + ", but there's no one there.");
					return null;
				case WALL:
					Global.errLog(Tags.GAME, "There should be an animate element at " + atMinDistance.x + ","
							+ atMinDistance.y + ", but there's a wall there.");
					return null;
				}
				throw Utils.newUnmatchedISE(sge.getKind());
			} else {
				Global.errLog(Tags.GAME, "There should be an animate element at " + atMinDistance.x + ","
						+ atMinDistance.y + ", but it Level-OOB.");
				return null;
			}
		}
	}

	/**
	 * @return The dominant position of {@code elements} within the grid, when
	 *         divided into 9 areas.
	 */
	public static Direction getDominantDirection(Iterable<? extends IAnimateElement> elements) {
		final EnumMap<Direction, Integer> dir2Frequency = new EnumMap<Direction, Integer>(Direction.class);
		for (IAnimateElement element : elements) {
			final Level<?> level = element.getLevel();
			if (level == null)
				/* Cannot do */
				continue;
			final int width = level.grid.map.length;
			final int height = width == 0 ? 0 : level.grid.map[0].length;
			final Coord c = element.toCoord();
			if (c.x < 0 || c.y < 0 || width <= c.x || height <= c.y) {
				Global.log(Tags.GAME, "Unexpected state", true);
				continue;
			}
			final Direction horizontal = getDominantDirection(true, width, c.x);
			final Direction vertical = getDominantDirection(false, height, c.y);
			final Direction res = Direction.combine(horizontal, vertical);
			if (res != null)
				dir2Frequency.put(res, (dir2Frequency.containsKey(res) ? dir2Frequency.get(res) : 0) + 1);
		}
		final Direction result = getKeyWithMaxValue(dir2Frequency);
		return result == null ? Direction.NONE : result;
	}

	/**
	 * @param level
	 * @param viewer
	 * @param target
	 */
	public static boolean hasLOS(Level<?> level, IAnimateElement viewer, Coord target) {
		assert level == viewer.getLevel();

		if (viewer.isPlayer()) {
			/* Try to use cached data */
			final Boolean b = level.visibleByPlayersFOV(target);
			if (b != null)
				return b;
			/* Fallback */
		}

		final double sightDistance = viewer.getRace().getSightDistance();
		if (!viewer.getAttributes().clairvoyant && sightDistance < viewer.toCoord().distance(target))
			/* Too far */
			return false;
		else
			return level.grid.calculateLOS(viewer, target);
	}

	public static boolean acceptsBarrel(IStackedGridElements sge) {
		switch (sge.getKind()) {
		case STACKABLE:
			final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
			switch (stack.getTerrainKind()) {
			case EMPTY:
			case GRASS:
				return true;
			case ALTAR:
			case BARREL:
			case CHEST:
			case DOOR:
			case SHALLOW_WATER:
			case STAIR_DOWN:
			case STAIR_UP:
			case WALL:
			case WATER:
				return false;
			}
			throw Utils.newUnmatchedISE(sge.getTerrainKind());
		case WALL:
			return false;
		}
		throw Utils.newUnmatchedISE(sge.getKind());
	}

	static /* @Nullable */ List<Coord> pullOrPush(Level<?> level, IAnimateElement ae, Direction d) {
		final List<Coord> result = pullOrPush0(level, ae, d);
		if (Global.DEBUG && result != null && !result.isEmpty()) {
			final Coord first = result.get(0);
			final Coord aec = ae.toCoord();
			final boolean push = first.equals(aec.translate(d));
			final boolean pull = first.equals(aec.translate(d.opposite()));
			assert push || pull;
			assert !(push && pull);
			final int howMany = result.size();
			Global.log(Tags.GAME,
					(push ? "Pushing" : "Pulling") + " " + howMany + " barrel" + Utils.plural(howMany),
					false);
		}
		return result;
	}

	private static/* @Nullable */ List<Coord> pullOrPush0(Level<?> level, IAnimateElement ae, Direction d) {
		/* Push has priority over pull, hence starting with push */
		final Coord aec = ae.toCoord();
		List<Coord> result = barrelsToTheOf(level, d, aec);
		if (result != null && !result.isEmpty()) {
			/*
			 * It's a push, the cell behind the barrels must allow to push the
			 * barrels
			 */
			final Coord last = result.get(result.size() - 1);
			final Coord afterLast = last.translate(d);
			if (!DungeonUtility.inLevel(level.grid.map, afterLast))
				return null;
			if (acceptsBarrel(level.grid.map[afterLast.x][afterLast.y]))
				return result;
		}
		result = barrelsToTheOf(level, d.opposite(), aec);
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
	 * @return The barrels to the {@code dir} of {@code c} or {@code null} if
	 *         none.
	 */
	private static /* @Nullable */ List<Coord> barrelsToTheOf(Level<?> level, Direction dir, Coord c) {
		List<Coord> result = null;
		Coord next = c;
		loop: while (true) {
			next = next.translate(dir);
			if (!DungeonUtility.inLevel(level.grid.map, next))
				break;
			final IStackedGridElements sge = level.grid.map[next.x][next.y];
			switch (sge.getKind()) {
			case STACKABLE:
				final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
				switch (stack.getTerrainKind()) {
				case BARREL:
					if (result == null)
						result = new LinkedList<Coord>();
					result.add(next);
					continue loop;
				case ALTAR:
				case CHEST:
				case DOOR:
				case EMPTY:
				case GRASS:
				case SHALLOW_WATER:
				case STAIR_DOWN:
				case STAIR_UP:
				case WALL:
				case WATER:
					break loop;
				}
				break;
			case WALL:
				break loop;
			}
			throw Utils.newUnmatchedISE(sge.getKind());
		}
		return result;
	}

	private static Direction getDominantDirection(boolean horizontal, int bound, int xory) {
		if (xory < (bound / 3))
			return horizontal ? Direction.LEFT : Direction.UP;
		else if (xory < ((bound * 2) / 3))
			return Direction.NONE;
		else
			return horizontal ? Direction.RIGHT : Direction.DOWN;
	}

	private static <T> /* @Nullable */ T getKeyWithMaxValue(Map<T, Integer> map) {
		int max = Integer.MIN_VALUE;
		T result = null;
		final Iterator<Map.Entry<T, Integer>> it = map.entrySet().iterator();
		while (it.hasNext()) {
			final Map.Entry<T, Integer> next = it.next();
			if (max < next.getValue())
				result = next.getKey();
		}
		return result;
	}

	private static boolean animateElementIsHidden(Level<?> level, Coord c) {
		final IStackedGridElements sge = level.grid.map[c.x][c.y];
		switch (sge.getKind()) {
		case STACKABLE:
			final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
			final IAnimateElement rider = stack.getRider();
			final IAnimateElement walker = stack.getWalker();
			final boolean rninja = rider != null && IAnimateElement.Util.isHidden(rider);
			final boolean wninja = walker != null && IAnimateElement.Util.isHidden(walker);
			return rninja && wninja;
		case WALL:
			assert false;
			return false;
		}
		throw Utils.newUnmatchedISE(sge.getKind());
	}

}
