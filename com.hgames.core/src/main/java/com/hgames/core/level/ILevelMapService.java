package com.hgames.core.level;

import java.util.Queue;
import java.util.Set;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.ui.OryxTheme;
import com.hgames.rhogue.generation.map.dungeon.Dungeon;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidai.DijkstraMap;
import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface ILevelMapService {

	public boolean compatibleWatermark(Zone zone, int watermark);

	public void computeNeighborsBits(OryxTheme otheme);

	/** @return The A* search map for {@code mkind} */
	public AStarSearch getAStarSearch(IAnimate animate);

	/** @return The A* search map for {@code mkind} */
	public DijkstraMap getDijkstraMap(IAnimate animate);

	public SearchMaps getSearchMaps(IAnimate animate);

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