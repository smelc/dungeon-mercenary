package com.hgames.core.level;

import java.util.Queue;
import java.util.Set;

import com.hgames.core.monster.MKind;
import com.hgames.rhogue.generation.map.Dungeon;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidai.DijkstraMap;
import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface ILevelMapService {

	public boolean compatibleWatermark(Zone zone, int watermark);

	/** @return The A* search map for {@code mkind} */
	public AStarSearch getAStarSearch(MKind mkind);

	/** @return The A* search map for {@code mkind} */
	public DijkstraMap getDijkstraMap(MKind mkind);

	public Level.SearchMaps getSearchMaps(MKind mkind);

	public Dungeon getDungeon();

	/**
	 * Please don't go crazy on this method, especially if {@code mandatory} holds.
	 * 
	 * @param mandatory
	 *            Whether it's for the mandatory path. In this case only cardinal
	 *            movements are allowed.
	 * @return The path between (xstart, ystart) and (xend, yend), that can be
	 *         walls; if any. This method handles that these cells aren't walkable.
	 */
	public /* @Nullable */ Queue<Coord> getPathBetweenWalls(int xstart, int ystart, int xend, int yend,
			boolean mandatory);

	/** Don't go crazy on this method */
	public /* @Nullable */ Set<Coord> getMandatoryPath();

}