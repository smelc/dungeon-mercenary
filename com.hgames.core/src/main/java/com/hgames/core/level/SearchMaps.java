package com.hgames.core.level;

import com.hgames.core.Global;
import com.hgames.lib.GwtIncompatible;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.dungeon.DungeonSymbol;

import squidpony.squidai.DijkstraMap;
import squidpony.squidmath.AStarSearch;

/**
 * The different search maps packed in a single object.
 * 
 * @author smelC
 */
public final class SearchMaps {

	private final Level<?, ?> level;

	/** For which monsters {@code this} is */
	public final SearchMaps.SearchMapsKind kind;

	/** Lazily allocated. Never visible as {@code null} outside Level. */
	protected AStarSearch starSearch;

	/** Lazily allocated. Never visible as {@code null} outside Level. */
	protected DijkstraMap dijsktraMap;

	private final AStarSearch.SearchType searchType;
	private final DijkstraMap.Measurement measurement;

	private SearchMaps(Level<?, ?> level, SearchMaps.SearchMapsKind kind, AStarSearch.SearchType searchType,
			DijkstraMap.Measurement measurement) {
		this.level = level;
		this.kind = kind;
		this.searchType = searchType;
		this.measurement = measurement;
	}

	protected static SearchMaps createForMonstersAndPlayers(Level<?, ?> level, SearchMaps.SearchMapsKind kind) {
		return new SearchMaps(level, kind, AStarSearch.SearchType.CHEBYSHEV, DijkstraMap.Measurement.CHEBYSHEV);
	}

	protected static SearchMaps createForMandatoryPath(Level<?, ?> level, SearchMaps.SearchMapsKind kind) {
		return new SearchMaps(level, kind, AStarSearch.SearchType.MANHATTAN, DijkstraMap.Measurement.MANHATTAN);
	}

	void initStarSearch(Level<?, ?> encloser) {
		starSearch = Searchs.aStarSearch(level, encloser.dungeon.getMap(), kind, searchType);
		if (Global.DEBUG) {
			Global.infoLog(Tags.GAME, "Initialized A* map for " + kind);
			// Global.infoLog(Tags.GAME, starSearch.toString());
		}
	}

	void initDijkstraSearch(Level<?, ?> encloser) {
		dijsktraMap = Searchs.dijkstraMap(level, encloser.dungeon.getMap(), kind, measurement);
		if (Global.DEBUG) {
			Global.infoLog(Tags.GAME, "Initialized Dijkstra map for " + kind);
			// Global.infoLog(Tags.GAME, dijsktraMap.toString());
		}
	}

	protected void update(int x, int y, DungeonSymbol rms) {
		if (starSearch != null) {
			final double weight = Searchs.aStarWeight(level, rms, kind, x, y);
			final int width = starSearch.getWidth();
			final int height = starSearch.getHeight();
			if (x < 0 || y < 0 || width <= x || height <= y)
				assert false;
			else
				starSearch.changeCellWeight(x, y, weight);
		}
		if (dijsktraMap != null) {
			final double weight = Searchs.dijsktraWeight(level, rms, kind, x, y);
			final int width = dijsktraMap.width;
			final int height = dijsktraMap.height;
			if (x < 0 || y < 0 || width <= x || height <= y)
				assert false;
			else
				dijsktraMap.physicalMap[x][y] = weight;
		}
	}

	@Override
	@GwtIncompatible
	public String toString() {
		final StringBuilder result = new StringBuilder();
		result.append(starSearch.toString());
		result.append(System.getProperty("line.separator"));
		result.append(dijsktraMap.toString());
		return result.toString();
	}

	/**
	 * @author smelC
	 */
	static enum SearchMapsKind {
		/** Monster that flies, so everywhere except walls */
		FLYING,
		/** Monster that walk on the ground */
		WALKER,
		/** Walker being surrounded by deep water */
		WALKER_IN_DEEP_WATER,
		/** Monster that lives in deep water */
		WATERBORN;
	}
}