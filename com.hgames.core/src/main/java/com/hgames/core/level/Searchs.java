package com.hgames.core.level;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.dungeon.DungeonSymbol;

import squidpony.squidai.DijkstraMap;
import squidpony.squidmath.AStarSearch;

/**
 * @author smelC
 */
public class Searchs {

	public static AStarSearch aStarSearch(Level<?, ?> level, DungeonSymbol[][] dungeon, SearchMaps.SearchMapsKind smk,
			AStarSearch.SearchType searchType) {
		final int width = dungeon.length;
		final int height = width == 0 ? 0 : dungeon[0].length;
		final double[][] weights = new double[width][height];
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				final DungeonSymbol rms = dungeon[x][y];
				if (rms == null) {
					Global.errLog(Tags.GENERATION, "Unexpected state in Level::getAStarSearch");
					weights[x][y] = 0d;
					continue;
				}

				weights[x][y] = aStarWeight(level, rms, smk, x, y);
			}
		}

		return new AStarSearch(weights, searchType);
	}

	static double aStarWeight(Level<?, ?> level, DungeonSymbol rms, SearchMaps.SearchMapsKind smk, int x, int y) {
		double result = 0;
		switch (smk) {
		case FLYING:
			/* Not affected by traps */
			return aStarFlyingWeight(rms);
		case WALKER:
			result = aStarClassicalWeight(rms, false);
			break;
		case WALKER_IN_DEEP_WATER:
			result = aStarClassicalWeight(rms, true);
			break;
		case WATERBORN:
			return aStarWaterbornWeight(rms);
		}
		if (level.isTrap(x, y))
			result += 10f;
		return result;
	}

	public static DijkstraMap dijkstraMap(Level<?, ?> level, DungeonSymbol[][] dungeon, SearchMaps.SearchMapsKind smk,
			DijkstraMap.Measurement measurement) {
		final int width = dungeon.length;
		final int height = width == 0 ? 0 : dungeon[0].length;
		final double[][] weights = new double[width][height];
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				final DungeonSymbol rms = dungeon[x][y];
				if (rms == null) {
					Global.errLog(Tags.GENERATION, "Unexpected state in Level::getAStarSearch");
					weights[x][y] = 0d;
					continue;
				}

				weights[x][y] = dijsktraWeight(level, rms, smk, x, y);
			}
		}

		return new DijkstraMap(weights, measurement);
	}

	static double dijsktraWeight(Level<?, ?> level, DungeonSymbol rms, SearchMaps.SearchMapsKind smk, int x, int y) {
		double result = 0;
		switch (smk) {
		case FLYING:
			/* Not affected by traps */
			return dijkstraFlyingWeight(rms);
		case WALKER:
			result = dijkstraClassicalWeight(rms, false);
			break;
		case WALKER_IN_DEEP_WATER:
			result = dijkstraClassicalWeight(rms, true);
			break;
		case WATERBORN:
			result = dijkstraWaterbornWeight(rms);
			break;
		}
		if (level.isTrap(x, y))
			result += 10f;
		return result;
	}

	private static double aStarClassicalWeight(DungeonSymbol rms, boolean inDeepWater) {
		switch (rms) {
		case DOOR:
		case FLOOR:
		case GRASS:
		case HIGH_GRASS:
			return 0.1d;
		case SHALLOW_WATER:
			return 1d;
		case CHASM:
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL:
			/* Impassable */
			return -1d;
		case DEEP_WATER:
			return inDeepWater ? 0.5d : /* Really don't like it */10d;
		}
		throw Utils.newUnmatchedISE(rms);
	}

	private static double aStarFlyingWeight(DungeonSymbol rms) {
		switch (rms) {
		case CHASM:
		case DOOR:
		case FLOOR:
		case GRASS:
		case HIGH_GRASS:
		case SHALLOW_WATER:
		case DEEP_WATER:
			return 0.1d;
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL:
			/* Impassable */
			return -1d;
		}
		throw Utils.newUnmatchedISE(rms);
	}

	private static double aStarWaterbornWeight(DungeonSymbol rms) {
		switch (rms) {
		case CHASM:
		case DOOR:
		case FLOOR:
		case GRASS:
		case HIGH_GRASS:
		case SHALLOW_WATER:
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL:
			/* impassable */
			return -1d;
		case DEEP_WATER:
			/* passable */
			return 0.1d;
		}
		throw Exceptions.newUnmatchedISE(rms);
	}

	private static double dijkstraClassicalWeight(DungeonSymbol rms, boolean inDeepWater) {
		switch (rms) {
		case DOOR:
		case FLOOR:
		case GRASS:
		case HIGH_GRASS:
		case SHALLOW_WATER:
			/* Passable */
			return DijkstraMap.FLOOR;
		case DEEP_WATER:
			return inDeepWater ? /* Passable */ DijkstraMap.FLOOR : /* Impassable */ DijkstraMap.WALL;
		case CHASM:
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL:
			/* Impassable */
			return DijkstraMap.WALL;
		}
		throw Exceptions.newUnmatchedISE(rms);
	}

	private static double dijkstraFlyingWeight(DungeonSymbol rms) {
		switch (rms) {
		case CHASM:
		case DOOR:
		case FLOOR:
		case GRASS:
		case HIGH_GRASS:
		case SHALLOW_WATER:
		case DEEP_WATER:
			/* Passable */
			return DijkstraMap.FLOOR;
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL:
			/* Impassable */
			return DijkstraMap.WALL;
		}
		throw Exceptions.newUnmatchedISE(rms);
	}

	private static double dijkstraWaterbornWeight(DungeonSymbol rms) {
		switch (rms) {
		case CHASM:
		case DOOR:
		case FLOOR:
		case GRASS:
		case HIGH_GRASS:
		case SHALLOW_WATER:
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL:
			/* impassable */
			return DijkstraMap.WALL;
		case DEEP_WATER:
			/* passable */
			return DijkstraMap.FLOOR;
		}
		throw Utils.newUnmatchedISE(rms);
	}

	public static double[][] astarMapForStairsPath(DungeonSymbol[][] rawMap) {
		final int w = rawMap.length;
		final int h = w == 0 ? 0 : rawMap[0].length;
		final double[][] map = new double[w][h];
		for (int x = 0; x < w; x++) {
			for (int y = 0; y < h; y++) {
				// Don't inline me, handy to debug
				final DungeonSymbol rms = rawMap[x][y];
				map[x][y] = astarMapWeightForStairsPath(rms);

			}
		}
		return map;
	}

	public static double astarMapWeightForStairsPath(DungeonSymbol rms) {
		switch (rms) {
		case DOOR:
		case FLOOR:
		case GRASS:
		case HIGH_GRASS:
		case SHALLOW_WATER:
			return 0.0;
		case STAIR_DOWN:
		case STAIR_UP:
			/*
			 * Yeah it's impassable for the player, but for path finding to work below, we
			 * need this.
			 */
			return 0.0;
		case CHASM:
		case WALL:
		case DEEP_WATER:
			/* Impassable */
			return -1;
		}
		throw Utils.newUnmatchedISE(rms);
	}
}
