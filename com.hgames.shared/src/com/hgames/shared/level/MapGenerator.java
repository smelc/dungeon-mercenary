package com.hgames.shared.level;

import java.util.Set;

import com.hgames.shared.Game.UnbuildableLevel;
import com.hgames.shared.grid.IGridConfiguration;

import squidpony.squidgrid.mapping.styled.TilesetType;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface MapGenerator {

	public GeneratedMap getRawMap(IGridConfiguration config, int depth) throws UnbuildableLevel;

	public /* @Nullable */ TilesetType getTilesetType(int depth);

	public int getWaterPercentage(int depth);

	public int getGrassPercentage(int depth);

	public int getDoorsPercentage(int depth);

	/**
	 * @author smelC
	 */
	public class GeneratedMap {

		public final char[][] rawMap;

		/** The path between stairs, that should not be blocked */
		public final Set<Coord> pathBetweenStairs;

		public GeneratedMap(char[][] rawMap, Set<Coord> pathBetweenStairs) {
			this.rawMap = rawMap;
			this.pathBetweenStairs = pathBetweenStairs;
		}

	}
}
