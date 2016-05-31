package com.hgames.shared.level;

import com.hgames.shared.Global;
import com.hgames.shared.Utils;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.grid.IGridConfiguration.RawMapSymbol;

import squidpony.SquidTags;
import squidpony.squidai.DijkstraMap;
import squidpony.squidmath.AStarSearch;

/**
 * @author smelC
 */
public class RawMap {

	public static AStarSearch astarSearch(IGridConfiguration config, char[][] map, boolean waterborn) {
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

				if (waterborn) {
					switch (rms) {
					case DOOR:
					case EMPTY:
					case GRASS:
					case SHALLOW_WATER:
					case STAIR_DOWN:
					case STAIR_UP:
					case WALL:
						/* impassable */
						weights[x][y] = -1d;
						continue;
					case WATER:
						/* passable */
						weights[x][y] = 0.1d;
						continue;
					}
					throw Utils.newUnmatchedISE(rms);
				} else {
					switch (rms) {
					case DOOR:
					case EMPTY:
					case GRASS:
						weights[x][y] = 0.1d;
						continue;
					case SHALLOW_WATER:
						weights[x][y] = 1d;
						continue;
					case STAIR_DOWN:
					case STAIR_UP:
					case WALL:
						/* Impassable */
						weights[x][y] = -1d;
						continue;
					case WATER:
						/* Really don't like it */
						weights[x][y] = 10d;
						continue;
					}
					throw Utils.newUnmatchedISE(rms);
				}
			}
		}

		return new AStarSearch(weights, AStarSearch.SearchType.CHEBYSHEV);
	}

	public static DijkstraMap dijkstraMap(IGridConfiguration config, char[][] map, boolean waterborn) {
		return new DijkstraMap(map, DijkstraMap.Measurement.CHEBYSHEV);
	}

}
