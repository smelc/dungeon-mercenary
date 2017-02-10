package com.hgames.core.dm.persistent;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import com.hgames.core.dm.attack.IAttacker;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.level.LevelGenerator;
import com.hgames.core.dm.level.Movable;
import com.hgames.core.dm.player.KillList;
import com.hgames.core.dm.scheduling.Scheduler;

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

	public final Map<Integer, List<Movable>> toAddToNewDepth;

	private static final long serialVersionUID = 65829460290901130L;

	public Save(String version, LevelGenerator lg, RNG stable, Scheduler scheduler, List<IAnimate> players,
			Map<IAnimate, KillList> killLists, Map<Integer, Level<T>> depthToLevel, int score,
			Map<IAnimate, IAttacker> killers, Map<Integer, List<Movable>> toAddToNewDepth) {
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
