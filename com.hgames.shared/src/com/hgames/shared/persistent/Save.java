package com.hgames.shared.persistent;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import com.hgames.shared.attack.IAttacker;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.level.Level;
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

	public final Scheduler scheduler;

	public final List<IAnimateElement> players;

	public final Map<IAnimateElement, KillList> killLists;

	public final Map<Integer, Level<T>> depthToLevel;

	public final int score;

	public final Map<IAnimateElement, IAttacker> killers;

	public final Map<Integer, List<IAnimateElement>> toAddToNewDepth;

	private static final long serialVersionUID = 65829460290901130L;

	public Save(String version, RNG stable, Scheduler scheduler, List<IAnimateElement> players,
			Map<IAnimateElement, KillList> killLists, Map<Integer, Level<T>> depthToLevel, int score,
			Map<IAnimateElement, IAttacker> killers, Map<Integer, List<IAnimateElement>> toAddToNewDepth) {
		this.version = version;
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
