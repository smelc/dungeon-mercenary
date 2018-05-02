package com.hgames.core.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.hgames.core.Utils;
import com.hgames.core.level.Level;
import com.hgames.rhogue.game.ILevelService;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * @param <T>
 *            The type of colors
 */
public final class GameLevelService<T> implements ILevelService<Level<T>> {

	private final Game<?, T> game;
	private final Map<Integer, Level<T>> depthToLevel = new HashMap<Integer, Level<T>>();

	public GameLevelService(Game<?, T> game) {
		this.game = game;
	}

	@Override
	public Level<T> getCurrentLevel() {
		return game.getCurrentLevel();
	}

	@Override
	public /* @Nullable */ Level<T> getDestination(Level<T> source, Coord exit, boolean createIfMissing) {
		if (exit.equals(source.start)) {
			final Level<T> result = depthToLevel.get(Integer.valueOf(source.getIdentifier() - 1));
			if (result == null) {
				if (source.getIdentifier() == Level.STARTING_DEPTH)
					/* That's normal */
					return null;
				if (createIfMissing)
					throw Utils.newImplementMeISE();
			}
			return result;
		} else if (exit.equals(source.exit)) {
			final Level<T> result = depthToLevel.get(Integer.valueOf(source.getIdentifier() + 1));
			if (result == null) {
				if (source.getIdentifier() == Level.MAX_DEPTH)
					/* That's normal */
					return null;
				if (createIfMissing)
					throw Utils.newImplementMeISE();
			}
			return result;
		} else
			return null;
	}

	@Override
	public List<Level<T>> getDestinations(Level<T> source, /* @Nullable */ List<Level<T>> acc) {
		final List<Level<T>> result;
		if (acc == null)
			result = new ArrayList<Level<T>>();
		else
			result = acc;
		if (source.start == null)
			assert false;
		else {
			final Level<T> before = getDestination(source, source.start, false);
			if (before != null)
				result.add(before);
		}
		if (source.exit != null) {
			final Level<T> after = getDestination(source, source.exit, false);
			if (after != null)
				result.add(after);
		}
		return result;
	}

	/* @Nullable */ Level<T> getLevelAtDepth(Integer depth) {
		return depthToLevel.get(depth);
	}

	Map<Integer, Level<T>> getSavedState() {
		return depthToLevel;
	}

	boolean hasLevelAtDepth(Integer depth) {
		return depthToLevel.containsKey(depth);
	}

	void put(int depth, Level<T> level) {
		this.depthToLevel.put(Integer.valueOf(depth), level);
	}

	void putAll(Map<Integer, Level<T>> extern) {
		this.depthToLevel.putAll(extern);
	}
}
