package com.hgames.shared.persistent;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import com.hgames.shared.attack.IAttacker;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.level.AddableToUncreatedLevel;
import com.hgames.shared.level.Level;
import com.hgames.shared.level.LevelGenerator;
import com.hgames.shared.player.KillList;
import com.hgames.shared.scheduling.Scheduler;

import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public final class Save<T> implements Serializable {

	/** Must be first in the stream */
	@SuppressWarnings("unused")
	private final String version;

	public final RNG stable;
	
	public final LevelGenerator lg;

	public final Scheduler scheduler;

	public final List<IAnimate> players;

	public final Map<IAnimate, KillList> killLists;

	public final Map<Integer, Level<T>> depthToLevel;

	public final int score;

	public final Map<IAnimate, IAttacker> killers;

	public final Map<Integer, List<AddableToUncreatedLevel>> toAddToNewDepth;

	private static final long serialVersionUID = 65829460290901130L;

	public Save(String version, LevelGenerator lg, RNG stable, Scheduler scheduler, List<IAnimate> players,
			Map<IAnimate, KillList> killLists, Map<Integer, Level<T>> depthToLevel, int score,
			Map<IAnimate, IAttacker> killers, Map<Integer, List<AddableToUncreatedLevel>> toAddToNewDepth) {
		this.version = version;
		this.lg = lg;
		this.stable = stable;
		this.scheduler = scheduler;
		this.players = players;
		this.killLists = killLists;
		this.depthToLevel = depthToLevel;
		this.score = score;
		this.killers = killers;
		this.toAddToNewDepth = toAddToNewDepth;
	}

}
