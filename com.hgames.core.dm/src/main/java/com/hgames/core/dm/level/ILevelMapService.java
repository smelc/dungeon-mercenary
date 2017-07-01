package com.hgames.core.dm.level;

import java.util.Queue;
import java.util.Set;

import com.hgames.core.dm.level.Level.SearchMaps;
import com.hgames.core.dm.monster.MKind;

import squidpony.squidai.DijkstraMap;
import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface ILevelMapService {

	/** @return The A* search map for {@code mkind} */
	public AStarSearch getAStarSearch(MKind mkind);

	/** @return The A* search map for {@code mkind} */
	public DijkstraMap getDijkstraMap(MKind mkind);

	public Level.SearchMaps getSearchMaps(MKind mkind);

	public char[][] getRawMap();

	/**
	 * Please don't go crazy on this method, especially if {@code mandatory}
	 * holds.
	 * 
	 * @param mandatory
	 *            Whether it's for the mandatory path. In this case only
	 *            cardinal movements are allowed.
	 * @return The path between (xstart, ystart) and (xend, yend), that can be
	 *         walls; if any. This method handles that these cells aren't
	 *         walkable.
	 */
	public /* @Nullable */ Queue<Coord> getPathBetweenWalls(int xstart, int ystart, int xend, int yend,
			boolean mandatory);

	/** Don't go crazy on this method */
	public /* @Nullable */ Set<Coord> getMandatoryPath();

}