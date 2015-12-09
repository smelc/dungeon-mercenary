package com.hgames.shared.level;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * A structure keeping track of which depths have been visited, and how many
 * times.
 * 
 * @author smelC
 */
public class DepthsSeenRecorder implements Serializable {

	/** For every depth, the number of times it got visited */
	protected final Map<Integer, Integer> backup;

	private static final long serialVersionUID = 4764744460033796196L;

	/**
	 * An empty recorder, adequate for a new game.
	 */
	public DepthsSeenRecorder() {
		this.backup = new HashMap<Integer, Integer>(8);
	}

	/**
	 * @param depth
	 * @return {@code true} if calling {@code add(depth)} would return
	 *         {@code true}.
	 */
	public boolean wouldBeNovel(int depth) {
		final Integer inThere = backup.get(depth);
		return inThere == null || /* Should not happen */ inThere == 0;
	}

	/**
	 * Record that {@code depth} is being visited.
	 * 
	 * @param depth
	 * @return Whether {@code depth} is being visited for the first time.
	 */
	public boolean add(int depth) {
		Integer value = backup.get(depth);
		if (value == null)
			value = 0;
		value++;
		backup.put(depth, value);
		return value == 1;
	}

	/**
	 * @param depth
	 * @return How many times {@code depth} has been seen.
	 */
	public int get(int depth) {
		final Integer value = backup.get(depth);
		return value == null ? 0 : value;

	}

	@Override
	public String toString() {
		return backup.toString();
	}
}
