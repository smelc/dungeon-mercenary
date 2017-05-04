package com.hgames.core.dm.level.specialroom;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.dm.item.IItemGenerator;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.level.LightLevelPlacement;
import com.hgames.core.dm.level.ZOIComputer;
import com.hgames.core.dm.monster.Monsters.MonstersFactory;
import com.hgames.core.dm.pool.HPool;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.zone.Zones;

import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public final class SpecialRoomCreatorInput {

	private final HPool pool;

	/** The item generator for the level */
	private final IItemGenerator iig;
	private final RNG stable;
	private final RNG detail;
	protected final EnumMultiset<SpecialRoomKind> history;
	protected /* @Nullable */ MonstersFactory mf;
	protected final Level<?> level;
	protected final List<Zone> availables;
	protected final Set<Coord> pathBetweenStairs;
	protected final ZOIComputer zoic;
	protected /* @Nullable */ LightLevelPlacement placement;
	protected final List<Item> items;

	private Map<Zone, Boolean> isWallDoorEncircled;
	private Map<Zone, Set<Coord>> zoneToEncirclingDoors;

	/**
	 * @param iig
	 * @param pathBetweenStairs
	 * @param zoic
	 * @param availables
	 *            A mutable list.
	 * @param items
	 *            Items to put in the level. Most important items are first, so
	 *            implementors should likely hit this list from the end. This
	 *            list should be muted when an item is consumed.
	 */
	public SpecialRoomCreatorInput(HPool pool, IItemGenerator iig, RNG stable, RNG detail,
			EnumMultiset<SpecialRoomKind> history, Level<?> level, Set<Coord> pathBetweenStairs,
			ZOIComputer zoic, List<Zone> availables, List<Item> items) {
		this.pool = pool;
		this.iig = iig;
		this.stable = stable;
		this.detail = detail;
		this.history = history;
		this.level = level;
		this.pathBetweenStairs = pathBetweenStairs;
		this.zoic = zoic;
		this.availables = availables;
		this.items = items;
	}

	/**
	 * @return Available zones for this creator. They are all guaranteed to have
	 *         a door/wall border (i.e. replacing the adjacent doors by walls
	 *         would created closed room).
	 */
	public final List<Zone> getAvailables() {
		return availables;
	}

	public IItemGenerator getItemGenerator() {
		return iig;
	}

	public Level<?> getLevel() {
		return level;
	}

	public HPool getPool() {
		return pool;
	}

	public EnumMultiset<SpecialRoomKind> getHistory() {
		return history;
	}

	public MonstersFactory getMonstersFactory() {
		if (mf == null)
			mf = new MonstersFactory();
		return mf;
	}

	public final Set<Coord> getPathBetweenStairs() {
		return pathBetweenStairs;
	}

	public final ZOIComputer getZOIComputer() {
		return zoic;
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

	public /* @Nullable */ Item getItem(boolean fstOrLast, boolean dry) {
		if (items.isEmpty())
			return null;
		final int idx = fstOrLast ? 0 : items.size() - 1;
		final Item item = items.get(idx);
		if (!dry)
			items.remove(idx);
		return item;
	}

	public boolean isWallDoorEncircled(Zone z) {
		assert getAvailables().contains(z);
		if (isWallDoorEncircled == null)
			isWallDoorEncircled = new HashMap<Zone, Boolean>();
		Boolean b = isWallDoorEncircled.get(z);
		if (b != null)
			/* Computed already */
			return b;
		final HashSet<Coord> buffer = pool.obtainSC();
		try {
			Zones.externalBorder(z, buffer);
			inspect: for (Coord c : buffer) {
				final IMapCell mc = level.getMapCellAt(c.x, c.y);
				if (mc == null)
					continue;
				switch (mc.getMapCellKind()) {
				case CHASM:
					b = false;
					break inspect;
				case FLOOR:
					final IMapCell.Floor floor = (IMapCell.Floor) mc;
					if (!floor.hasAttribute(FloorAttribute.DOOR)) {
						b = false;
						break inspect;
					}
					continue;
				case WALL:
					continue;
				}
				throw Utils.newUnmatchedMapCellKind(mc);
			}
		} finally {
			pool.freeSC(buffer);
		}
		if (b == null)
			b = true;
		/* Store result */
		isWallDoorEncircled.put(z, b);
		return b;
	}

	public Set<Coord> getEncirclingDoors(Zone z) {
		assert getAvailables().contains(z);
		if (zoneToEncirclingDoors == null)
			zoneToEncirclingDoors = new HashMap<Zone, Set<Coord>>();
		if (zoneToEncirclingDoors.containsKey(z))
			return zoneToEncirclingDoors.get(z);
		final Set<Coord> result = new HashSet<Coord>();
		zoneToEncirclingDoors.put(z, result);
		final HashSet<Coord> buffer = pool.obtainSC();
		try {
			Zones.externalBorder(z, buffer);
			for (Coord c : buffer) {
				final IMapCell mc = level.getMapCellAt(c.x, c.y);
				if (mc == null)
					continue;
				switch (mc.getMapCellKind()) {
				case CHASM:
				case WALL:
					continue;
				case FLOOR:
					final IMapCell.Floor floor = (IMapCell.Floor) mc;
					if (floor.hasAttribute(FloorAttribute.DOOR))
						result.add(c);
					continue;
				}
				throw Utils.newUnmatchedMapCellKind(mc);
			}
		} finally {
			pool.freeSC(buffer);
		}
		return result;
	}
}
