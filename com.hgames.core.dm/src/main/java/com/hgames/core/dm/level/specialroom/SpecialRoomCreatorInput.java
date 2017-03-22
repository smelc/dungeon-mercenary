package com.hgames.core.dm.level.specialroom;

import java.util.List;
import java.util.Set;

import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.level.LightLevelPlacement;
import com.hgames.lib.collection.multiset.EnumMultiset;

import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public final class SpecialRoomCreatorInput {

	private final RNG stable;
	private final RNG detail;
	protected final EnumMultiset<SpecialRoomKind> history;
	protected final Level<?> level;
	protected final List<Zone> availables;
	protected final Set<Coord> pathBetweenStairs;
	protected /* @Nullable */ LightLevelPlacement placement;

	/**
	 * @param pathBetweenStairs
	 * @param availables
	 *            A mutable list.
	 */
	public SpecialRoomCreatorInput(RNG stable, RNG detail, EnumMultiset<SpecialRoomKind> history,
			Level<?> level, Set<Coord> pathBetweenStairs, List<Zone> availables) {
		this.stable = stable;
		this.detail = detail;
		this.history = history;
		this.level = level;
		this.pathBetweenStairs = pathBetweenStairs;
		this.availables = availables;
	}

	/**
	 * @return Available zones for this creator. They are all guaranteed to have
	 *         a door/wall border (i.e. replacing the adjacent doors by walls
	 *         would created closed room).
	 */
	public final List<Zone> getAvailables() {
		return availables;
	}

	public EnumMultiset<SpecialRoomKind> getHistory() {
		return history;
	}

	public final Set<Coord> getPathBetweenStairs() {
		return pathBetweenStairs;
	}

	public LightLevelPlacement getPlacement() {
		if (placement == null)
			placement = new LightLevelPlacement(level, stable, detail);
		return placement;
	}

	public RNG getStableRNG() {
		return stable;
	}

	public RNG getDetailRNG() {
		return detail;
	}
}
