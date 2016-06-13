package com.hgames.shared.level;

import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.gridelement.IAnimateElement;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class LevelUtils {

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

}
