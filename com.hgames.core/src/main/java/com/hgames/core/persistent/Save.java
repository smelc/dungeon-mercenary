package com.hgames.core.persistent;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.core.level.LevelGenerator;
import com.hgames.core.level.Movable;
import com.hgames.core.player.PlayerState;
import com.hgames.core.scheduling.Scheduler;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public final class Save<T> implements Serializable {

	/** Must be first in the stream */
	@SuppressWarnings("unused")
	private final String version;
	public final IRNG stable;
	public final LevelGenerator<T> lg;
	public final Scheduler scheduler;
	public final Map<IAnimate, PlayerState> pstates;
	public final Map<Integer, Level<T>> depthToLevel;
	public final int score;
	public final Map<Integer, List<Movable>> toAddToNewDepth;

	private static final long serialVersionUID = 65829460290901130L;

	public Save(String version, LevelGenerator<T> lg, IRNG stable, Scheduler scheduler,
			Map<IAnimate, PlayerState> pstates, Map<Integer, Level<T>> depthToLevel, int score,
			Map<Integer, List<Movable>> toAddToNewDepth) {
		this.version = version;
		this.lg = lg;
		this.stable = stable;
		this.scheduler = scheduler;
		this.pstates = pstates;
		this.depthToLevel = depthToLevel;
		this.score = score;
		this.toAddToNewDepth = toAddToNewDepth;
	}

}
