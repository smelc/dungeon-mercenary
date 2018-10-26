package com.hgames.core.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.hgames.core.level.Level;
import com.hgames.core.title.HTitle;
import com.hgames.rhogue.game.ILevelService;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 * @param <T>
 *            The type of colors
 */
public final class GameLevelService<I extends ILevelIdentifier, T> implements ILevelService<Level<I, T>> {

	private final Game<I, T> game;
	private final Map<I, Level<I, T>> levelIDToLevel = new HashMap<I, Level<I, T>>();

	public GameLevelService(Game<I, T> game) {
		this.game = game;
	}

	@Override
	public Level<I, T> getCurrentLevel() {
		return game.getCurrentLevel();
	}

	@Override
	public List<Level<I, T>> getDestinations(Level<I, T> source, /* @Nullable */ List<Level<I, T>> acc,
			boolean beingScheduled) {
		final List<Level<I, T>> result;
		if (acc == null)
			result = new ArrayList<Level<I, T>>();
		else
			result = acc;
		final HTitle<I> title = game.getTitle();
		final IGamePool<I, T> gpool = game.getGamePool();
		final ArrayList<I> levelIDs = gpool.obtainLevelIDList();
		try {
			title.addConnections(source.getIdentifier(), true, levelIDs, true);
			final int nbc = levelIDs.size();
			for (int i = 0; i < nbc; i++) {
				final I adjacent = levelIDs.get(i);
				if (adjacent == null) {
					assert false;
					continue;
				}
				final Level<I, T> neighbor = levelIDToLevel.get(adjacent);
				if (neighbor != null && (!beingScheduled || game.isBeingScheduled(neighbor)))
					result.add(neighbor);
			}
		} finally {
			gpool.freeLevelIDList(levelIDs);
		}
		return result;
	}

	public /* @Nullable */ Level<I, T> getLevelAtDepth(I depth) {
		return levelIDToLevel.get(depth);
	}

	Map<I, Level<I, T>> getSavedState() {
		return levelIDToLevel;
	}

	boolean hasLevelAtDepth(I depth) {
		return levelIDToLevel.containsKey(depth);
	}

	void put(I depth, Level<I, T> level) {
		this.levelIDToLevel.put(depth, level);
	}

	void putAll(Map<I, Level<I, T>> extern) {
		this.levelIDToLevel.putAll(extern);
	}
}
