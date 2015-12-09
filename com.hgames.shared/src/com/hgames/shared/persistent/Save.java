package com.hgames.shared.persistent;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.level.DepthsSeenRecorder;
import com.hgames.shared.level.Level;
import com.hgames.shared.player.KillList;
import com.hgames.shared.scheduling.Scheduler;

import squidpony.squidmath.RNG;

/**
 * @author Clément Hurlin
 */
public final class Save implements Serializable {

	/** Must be first in the stream */
	@SuppressWarnings("unused")
	/* FIXME CH USE ME */
	private final String version;

	public final RNG stable;

	public final Scheduler scheduler;

	public final List<IAnimateElement> players;

	public final Level<?> current;

	public final Map<IAnimateElement, KillList> killLists;

	public final DepthsSeenRecorder depthsSeen;

	private static final long serialVersionUID = 65829460290901130L;

	public Save(String version, RNG stable, Scheduler scheduler, List<IAnimateElement> players,
			Level<?> current, Map<IAnimateElement, KillList> killLists, DepthsSeenRecorder depthsSeen) {
		this.version = version;
		this.stable = stable;
		this.scheduler = scheduler;
		this.players = players;
		this.current = current;
		this.killLists = killLists;
		this.depthsSeen = depthsSeen;
	}

}
