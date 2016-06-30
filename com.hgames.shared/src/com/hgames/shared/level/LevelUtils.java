package com.hgames.shared.level;

import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;

import squidpony.squidgrid.Direction;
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
			final boolean rninja = rider != null && rider.getMonsterKind().isNinja()
					&& !rider.getAttributes().discovered;
			final boolean wninja = walker != null && walker.getMonsterKind().isNinja()
					&& !walker.getAttributes().discovered;
			return rninja && wninja;
		case WALL:
			assert false;
			return false;
		}
		throw Utils.newUnmatchedISE(sge.getKind());
	}

}
