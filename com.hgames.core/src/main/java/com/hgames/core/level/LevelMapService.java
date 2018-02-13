package com.hgames.core.level;

import java.util.Collections;
import java.util.Queue;
import java.util.Set;

import com.hgames.core.Utils;
import com.hgames.core.level.Level.SearchMaps;
import com.hgames.core.level.Level.SearchMapsKind;
import com.hgames.core.monster.MKind;
import com.hgames.rhogue.generation.map.Dungeon;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidai.DijkstraMap;
import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class LevelMapService implements ILevelMapService {

	private final Level<?> level;

	LevelMapService(Level<?> level) {
		this.level = level;
	}

	@Override
	public boolean compatibleWatermark(Zone zone, int watermark) {
		return level.dprepper.compatibleWatermark(watermark, zone);
	}

	@Override
	public AStarSearch getAStarSearch(MKind mkind) {
		final SearchMaps smaps = level.initSearchMaps(SearchMapsKind.of(mkind));
		if (smaps.starSearch == null)
			smaps.initStarSearch(level);
		return smaps.starSearch;
	}

	@Override
	public DijkstraMap getDijkstraMap(MKind mkind) {
		final SearchMaps smaps = level.initSearchMaps(SearchMapsKind.of(mkind));
		if (smaps.dijsktraMap == null)
			smaps.initDijkstraSearch(level);
		return smaps.dijsktraMap;
	}

	@Override
	public SearchMaps getSearchMaps(MKind mkind) {
		final SearchMapsKind smk = SearchMapsKind.of(mkind);
		level.initSearchMaps(smk);
		switch (smk) {
		case CLASSICAL:
			return level.groundMap;
		case FLYING:
			return level.flyersMap;
		case WATERBORN:
			return level.waterbornMap;
		}
		throw Utils.newUnmatchedISE(smk);
	}

	@Override
	public Dungeon getDungeon() {
		return level.dungeon;
	}

	@Override
	public /* @Nullable */ Queue<Coord> getPathBetweenWalls(int xstart, int ystart, int xend, int yend,
			boolean mandatory) {
		final Coord altStart = level.grid.findClosestWalkableToGoTo(mandatory, Coord.get(xstart, ystart), false);
		if (altStart == null)
			return null;
		final Coord altDest = level.grid.findClosestWalkableToGoTo(mandatory, Coord.get(xend, yend), false);
		if (altDest == null)
			return null;
		final AStarSearch astar;
		if (mandatory) {
			final SearchMaps smaps = SearchMaps.createForMandatoryPath(SearchMapsKind.CLASSICAL);
			smaps.initStarSearch(level);
			astar = smaps.starSearch;
			// By initStarSearch
			assert astar != null;
		} else
			// This map isn't adequate for the mandatory path, since it allows
			// diagonal movement.
			astar = getAStarSearch(MKind.PLAYER);
		return astar.path(altStart, altDest);
	}

	@Override
	public /* @Nullable */ Set<Coord> getMandatoryPath() {
		return level.mandatoryPath == null ? null : Collections.unmodifiableSet(level.mandatoryPath);
	}

}
