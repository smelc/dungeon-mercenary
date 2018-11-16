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
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 */
public final class Save<I extends ILevelIdentifier, T> implements Serializable {

	/** Must be first in the stream */
	private final String version;
	public final Serializable stableRNG;
	/** The level generator, or null if not included in saves */
	public final /* @Nullable */ LevelGenerator<I, T> lg;
	public final Scheduler scheduler;
	public final Map<IAnimate, PlayerState> pstates;
	public final Map<I, Level<I, T>> depthToLevel;
	public final int score;
	public final Map<I, List<Movable>> toAddToNewDepth;

	/** This one is managed externally (set witly by {@code GDXGame#toSave}) */
	public /* @Nullable */ WorldSave wsave;

	private static final long serialVersionUID = 65829460290901130L;

	public Save(String version, LevelGenerator<I, T> lg, Serializable stableRNG, Scheduler scheduler,
			Map<IAnimate, PlayerState> pstates, Map<I, Level<I, T>> depthToLevel, int score,
			Map<I, List<Movable>> toAddToNewDepth) {
		this.version = version;
		this.lg = lg != null && lg.isSaved() ? lg : null;
		this.stableRNG = stableRNG;
		this.scheduler = scheduler;
		this.pstates = pstates;
		this.depthToLevel = depthToLevel;
		this.score = score;
		this.toAddToNewDepth = toAddToNewDepth;
		this.wsave = null;
	}

	public Save() {
		this.version = null;
		this.lg = null;
		this.stableRNG = null;
		this.scheduler = null;
		this.pstates = null;
		this.depthToLevel = null;
		this.score = 0;
		this.toAddToNewDepth = null;
		this.wsave = null;
	}

	public boolean isWorldOnly() {
		return this.version == null && this.lg == null && this.stableRNG == null && this.scheduler == null
				&& this.pstates == null && this.depthToLevel == null && this.score == 0 && this.toAddToNewDepth == null
				&& this.wsave != null;
	}

	public IAnimate firstPlayer() {
		if (pstates == null || pstates.isEmpty()) return null;
		return pstates.keySet().iterator().next();
	}

	/** @return The number of players with a level set */
	public int nbPlayersWithALevelSet() {
		int result = 0;
		if (pstates != null) {
			for (IAnimate player : pstates.keySet()) {
				if (player.hasLevel())
					result++;
			}
		}
		return result;
	}

}
