package com.hgames.core.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.hgames.core.Utils;
import com.hgames.core.level.Level;
import com.hgames.rhogue.game.ILevelService;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * @param <T>
 *            The type of colors
 */
public final class GameLevelService<I extends ILevelIdentifier, T> implements ILevelService<Level<I, T>> {

	private final Game<I, T> game;
	private final Map<I, Level<I, T>> depthToLevel = new HashMap<I, Level<I, T>>();

	public GameLevelService(Game<I, T> game) {
		this.game = game;
	}

	@Override
	public Level<I, T> getCurrentLevel() {
		return game.getCurrentLevel();
	}

	@Override
	public /* @Nullable */ Level<I, T> getDestination(Level<I, T> source, Coord exit, boolean createIfMissing) {
		if (exit.equals(source.start)) {
			final Level<I, T> result = depthToLevel.get(source.getIdentifier().getPrevious());
			if (result == null) {
				if (createIfMissing)
					throw Utils.newImplementMeISE();
				return null;
			}
			return result;
		} else if (exit.equals(source.exit)) {
			final Level<I, T> result = depthToLevel.get(source.getIdentifier().getNext());
			if (result == null) {
				if (createIfMissing)
					throw Utils.newImplementMeISE();
				return null;
			}
			return result;
		} else
			return null;
	}

	@Override
	public List<Level<I, T>> getDestinations(Level<I, T> source, /* @Nullable */ List<Level<I, T>> acc) {
		final List<Level<I, T>> result;
		if (acc == null)
			result = new ArrayList<Level<I, T>>();
		else
			result = acc;
		if (source.start == null)
			assert false;
		else {
			final Level<I, T> before = getDestination(source, source.start, false);
			if (before != null)
				result.add(before);
		}
		if (source.exit != null) {
			final Level<I, T> after = getDestination(source, source.exit, false);
			if (after != null)
				result.add(after);
		}
		return result;
	}

	/* @Nullable */ Level<I, T> getLevelAtDepth(I depth) {
		return depthToLevel.get(depth);
	}

	Map<I, Level<I, T>> getSavedState() {
		return depthToLevel;
	}

	boolean hasLevelAtDepth(I depth) {
		return depthToLevel.containsKey(depth);
	}

	void put(I depth, Level<I, T> level) {
		this.depthToLevel.put(depth, level);
	}

	void putAll(Map<I, Level<I, T>> extern) {
		this.depthToLevel.putAll(extern);
	}
}
