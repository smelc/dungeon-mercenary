package com.hgames.shared.level;

import com.hgames.shared.Global;
import com.hgames.shared.Utils;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.grid.IGridConfiguration.RawMapSymbol;
import com.hgames.shared.level.Level.SearchMapsKind;

import squidpony.SquidTags;
import squidpony.squidai.DijkstraMap;
import squidpony.squidmath.AStarSearch;

/**
 * @author smelC
 */
public class RawMap {

	public static AStarSearch astarSearch(IGridConfiguration config, char[][] map, SearchMapsKind smk) {
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;
		final double[][] weights = new double[width][height];
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				final RawMapSymbol rms = config.interpret(map[x][y]);
				if (rms == null) {
					Global.errLog(SquidTags.GENERATION, "Unexpected state in Level::getAStarSearch");
					weights[x][y] = 0d;
					continue;
				}

				switch (smk) {
				case WATERBORN:
					weights[x][y] = aStarWaterbornWeight(rms);
					continue;
				case FLYING:
					weights[x][y] = aStarFlyingWeight(rms);
					continue;
				case CLASSICAL:
					weights[x][y] = aStarClassicalWeight(rms);
					continue;
				}
			}
		}

		return new AStarSearch(weights, AStarSearch.SearchType.CHEBYSHEV);
	}

	public static DijkstraMap dijkstraMap(IGridConfiguration config, char[][] map, SearchMapsKind smk) {
		switch (smk) {
		case CLASSICAL:
		case FLYING:
		case WATERBORN:
			final int width = map.length;
			final int height = width == 0 ? 0 : map[0].length;
			final double[][] weights = new double[width][height];
			for (int x = 0; x < width; x++) {
				for (int y = 0; y < height; y++) {
					final RawMapSymbol rms = config.interpret(map[x][y]);
					if (rms == null) {
						Global.errLog(SquidTags.GENERATION, "Unexpected state in Level::getAStarSearch");
						weights[x][y] = 0d;
						continue;
					}

					switch (smk) {
					case WATERBORN:
						weights[x][y] = dijkstraWaterbornWeight(rms);
						continue;
					case FLYING:
						weights[x][y] = dijkstraFlyingWeight(rms);
						continue;
					case CLASSICAL:
						weights[x][y] = dijkstraClassicalWeight(rms);
						continue;
					}
					throw Utils.newUnmatchedISE(smk);
				}
			}

			return new DijkstraMap(weights, DijkstraMap.Measurement.CHEBYSHEV);
		}
		throw Utils.newUnmatchedISE(smk);
	}

	private static double aStarClassicalWeight(RawMapSymbol rms) {
		switch (rms) {
		case DOOR:
		case EMPTY:
		case GRASS:
			return 0.1d;
		case SHALLOW_WATER:
			return 1d;
		case CHASM:
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL:
			/* Impassable */
			return -1d;
		case WATER:
			/* Really don't like it */
			return 10d;
		}
		throw Utils.newUnmatchedISE(rms);
	}

	private static double aStarFlyingWeight(RawMapSymbol rms) {
		switch (rms) {
		case CHASM:
		case DOOR:
		case EMPTY:
		case GRASS:
		case SHALLOW_WATER:
		case WATER:
			return 0.1d;
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL:
			/* Impassable */
			return -1d;
		}
		throw Utils.newUnmatchedISE(rms);
	}

	private static double aStarWaterbornWeight(RawMapSymbol rms) {
		switch (rms) {
		case CHASM:
		case DOOR:
		case EMPTY:
		case GRASS:
		case SHALLOW_WATER:
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL:
			/* impassable */
			return -1d;
		case WATER:
			/* passable */
			return 0.1d;
		}
		throw Utils.newUnmatchedISE(rms);
	}

	private static double dijkstraClassicalWeight(RawMapSymbol rms) {
		switch (rms) {
		case DOOR:
		case EMPTY:
		case GRASS:
		case SHALLOW_WATER:
			/* Passable */
			return DijkstraMap.FLOOR;
		case CHASM:
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL:
		case WATER:
			/* Impassable */
			return DijkstraMap.WALL;
		}
		throw Utils.newUnmatchedISE(rms);
	}

	private static double dijkstraFlyingWeight(RawMapSymbol rms) {
		switch (rms) {
		case CHASM:
		case DOOR:
		case EMPTY:
		case GRASS:
		case SHALLOW_WATER:
		case WATER:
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

	private static double dijkstraWaterbornWeight(RawMapSymbol rms) {
		switch (rms) {
		case CHASM:
		case DOOR:
		case EMPTY:
		case GRASS:
		case SHALLOW_WATER:
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL:
			/* impassable */
			return DijkstraMap.WALL;
		case WATER:
			/* passable */
			return DijkstraMap.FLOOR;
		}
		throw Utils.newUnmatchedISE(rms);
	}

}
