package com.hgames.core.level;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.grid.DungeonSymbols;
import com.hgames.core.level.Level.SearchMapsKind;
import com.hgames.rhogue.generation.map.DungeonSymbol;

import squidpony.SquidTags;
import squidpony.squidai.DijkstraMap;
import squidpony.squidmath.AStarSearch;

/**
 * @author smelC
 */
public class Searchs {

	public static AStarSearch aStarSearch(char[][] rawMap, SearchMapsKind smk,
			AStarSearch.SearchType searchType) {
		final int width = rawMap.length;
		final int height = width == 0 ? 0 : rawMap[0].length;
		final double[][] weights = new double[width][height];
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				final DungeonSymbol rms = DungeonSymbols.ofSym(rawMap[x][y]);
				if (rms == null) {
					Global.errLog(SquidTags.GENERATION, "Unexpected state in Level::getAStarSearch");
					weights[x][y] = 0d;
					continue;
				}

				weights[x][y] = aStarWeight(rms, smk);
			}
		}

		return new AStarSearch(weights, searchType);
	}

	static double aStarWeight(DungeonSymbol rms, SearchMapsKind smk) {
		switch (smk) {
		case WATERBORN:
			return aStarWaterbornWeight(rms);
		case FLYING:
			return aStarFlyingWeight(rms);
		case CLASSICAL:
			return aStarClassicalWeight(rms);
		}
		throw Utils.newUnmatchedISE(smk);
	}

	public static DijkstraMap dijkstraMap(char[][] rawMap, SearchMapsKind smk,
			DijkstraMap.Measurement measurement) {
		switch (smk) {
		case CLASSICAL:
		case FLYING:
		case WATERBORN:
			final int width = rawMap.length;
			final int height = width == 0 ? 0 : rawMap[0].length;
			final double[][] weights = new double[width][height];
			for (int x = 0; x < width; x++) {
				for (int y = 0; y < height; y++) {
					final DungeonSymbol rms = DungeonSymbols.ofSym(rawMap[x][y]);
					if (rms == null) {
						Global.errLog(SquidTags.GENERATION, "Unexpected state in Level::getAStarSearch");
						weights[x][y] = 0d;
						continue;
					}

					weights[x][y] = dijsktraWeight(rms, smk);
				}
			}

			return new DijkstraMap(weights, measurement);
		}
		throw Utils.newUnmatchedISE(smk);
	}

	static double dijsktraWeight(DungeonSymbol rms, SearchMapsKind smk) {
		switch (smk) {
		case WATERBORN:
			return dijkstraWaterbornWeight(rms);
		case FLYING:
			return dijkstraFlyingWeight(rms);
		case CLASSICAL:
			return dijkstraClassicalWeight(rms);
		}
		throw Utils.newUnmatchedISE(smk);
	}

	private static double aStarClassicalWeight(DungeonSymbol rms) {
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
			/* Really don't like it */
			return 10d;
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
		throw Utils.newUnmatchedISE(rms);
	}

	private static double dijkstraClassicalWeight(DungeonSymbol rms) {
		switch (rms) {
		case DOOR:
		case FLOOR:
		case GRASS:
		case HIGH_GRASS:
		case SHALLOW_WATER:
			/* Passable */
			return DijkstraMap.FLOOR;
		case CHASM:
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL:
		case DEEP_WATER:
			/* Impassable */
			return DijkstraMap.WALL;
		}
		throw Utils.newUnmatchedISE(rms);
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
		throw Utils.newUnmatchedISE(rms);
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

	public static double[][] astarMapForStairsPath(char[][] rawMap) {
		final int w = rawMap.length;
		final int h = w == 0 ? 0 : rawMap[0].length;
		final double[][] map = new double[w][h];
		for (int x = 0; x < w; x++) {
			for (int y = 0; y < h; y++) {
				// Don't inline me, handy to debug
				final char c = rawMap[x][y];
				final DungeonSymbol rms = DungeonSymbols.ofSym(c);
				if (rms == null) {
					assert false;
					/* In doubt */
					map[x][y] = -1;
					continue;
				} else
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
			 * Yeah it's impassable for the player, but for path finding to work
			 * below, we need this.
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
