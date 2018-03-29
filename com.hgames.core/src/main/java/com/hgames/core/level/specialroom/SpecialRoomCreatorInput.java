package com.hgames.core.level.specialroom;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.item.IItemGenerator;
import com.hgames.core.item.Item;
import com.hgames.core.level.AvailableZones;
import com.hgames.core.level.Level;
import com.hgames.core.level.LevelGenerator;
import com.hgames.core.level.LightLevelPlacement;
import com.hgames.core.monster.HMonstersGenerator;
import com.hgames.core.monster.MonstersFactory;
import com.hgames.core.pool.HPool;
import com.hgames.rhogue.zone.Zone;
import com.hgames.rhogue.zone.Zones;

import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public final class SpecialRoomCreatorInput {

	private final HPool pool;

	private final LevelGenerator<?> lg;
	/** The item generator for the level */
	private final IItemGenerator iig;
	private final IRNG stable;
	private final IRNG detail;
	protected final MonstersFactory mf;
	protected final Level<?> level;
	protected final AvailableZones availables;
	protected final Set<Coord> pathBetweenStairs;
	protected /* @Nullable */ LightLevelPlacement placement;
	protected final List<Item> itemsToPutInLevel;

	/** This map is mutated externally */
	protected /* @Nullable */ EnumMap<SpecialRoomKind, ? extends List<? extends SpecialRoomCreatorResult<?>>> generateds;

	private Map<Zone, Boolean> isWallDoorEncircled;
	private /* @Nullable */ Map<Zone, Set<Coord>> zoneToEncirclingDoors;
	private /* @Nullable */ Map<Zone, Set<Coord>> zoneToNonWallEncirclers;

	/**
	 * @param iig
	 * @param pathBetweenStairs
	 * @param zoic
	 * @param availables
	 *            A mutable list.
	 * @param items
	 *            Items to put in the level. Most important items are first, so
	 *            implementors should likely hit this list from the end. This list
	 *            should be muted when an item is consumed.
	 */
	public SpecialRoomCreatorInput(HPool pool, LevelGenerator<?> lg, IItemGenerator iig, IRNG stable, IRNG detail,
			Level<?> level, Set<Coord> pathBetweenStairs, AvailableZones availables, List<Item> items,
			/* @Nullable */ EnumMap<SpecialRoomKind, ? extends List<? extends SpecialRoomCreatorResult<?>>> generateds) {
		this.pool = pool;
		this.lg = lg;
		this.iig = iig;
		this.stable = stable;
		this.detail = detail;
		this.mf = MonstersFactory.get();
		this.level = level;
		this.pathBetweenStairs = pathBetweenStairs;
		this.availables = availables;
		this.itemsToPutInLevel = items;
		this.generateds = generateds;
	}

	public final AvailableZones getAvailables() {
		return availables;
	}

	public IItemGenerator getItemGenerator() {
		return iig;
	}

	/**
	 * @return Rooms generated so far, for {@link SpecialRoomKind kinds} that
	 *         require {@link SpecialRoomKind#trackGeneratedRooms() it}.
	 */
	public Map<SpecialRoomKind, ? extends List<? extends SpecialRoomCreatorResult<?>>> getGenerateds() {
		if (generateds == null)
			return Collections.emptyMap();
		else
			return generateds;
	}

	public Level<?> getLevel() {
		return level;
	}

	public MonstersFactory getMonstersFactory() {
		return mf;
	}

	public HMonstersGenerator getMonstersGenerator() {
		return lg.getMonsterGenerator();
	}

	public final Set<Coord> getPathBetweenStairs() {
		return pathBetweenStairs;
	}

	public LightLevelPlacement getPlacement() {
		if (placement == null)
			placement = new LightLevelPlacement(level, null, stable, detail);
		return placement;
	}

	public HPool getPool() {
		return pool;
	}

	public IRNG getStableRNG() {
		return stable;
	}

	public IRNG getDetailRNG() {
		return detail;
	}

	/**
	 * @param fstOrLast
	 * @param dry
	 * @return Items to put in the level. Most important items are first, so
	 *         implementors should likely hit this list from the end. This list
	 *         should be muted when an item is consumed.
	 */
	public /* @Nullable */ Item getItemToPutInLevel(boolean fstOrLast, boolean dry) {
		if (itemsToPutInLevel.isEmpty())
			return null;
		final int idx = fstOrLast ? 0 : itemsToPutInLevel.size() - 1;
		final Item item = itemsToPutInLevel.get(idx);
		if (!dry)
			itemsToPutInLevel.remove(idx);
		return item;
	}

	public boolean isWallDoorEncircled(Zone z) {
		assert availables.contains(z);
		if (isWallDoorEncircled == null)
			isWallDoorEncircled = new HashMap<Zone, Boolean>();
		Boolean b = isWallDoorEncircled.get(z);
		if (b != null)
			/* Computed already */
			return b.booleanValue();
		final HashSet<Coord> buffer = pool.obtainSC();
		try {
			Zones.externalBorder(z, buffer);
			inspect: for (Coord c : buffer) {
				final IMapCell mc = level.getMapCellAt(c.x, c.y);
				if (mc == null)
					continue;
				switch (mc.getMapCellKind()) {
				case CHASM:
					b = Boolean.FALSE;
					break inspect;
				case FLOOR:
					final IMapCell.Floor floor = (IMapCell.Floor) mc;
					if (!floor.hasAttribute(FloorAttribute.DOOR)) {
						b = Boolean.FALSE;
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
			b = Boolean.TRUE;
		/* Store result */
		isWallDoorEncircled.put(z, b);
		return b.booleanValue();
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
				final IMapCell mc = level.getMapCellAt(c);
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

	/**
	 * @param z
	 * @return Cells on {@code z}'s external border that aren't walls.
	 */
	public Set<Coord> getEncirclingNonWalls(Zone z) {
		assert getAvailables().contains(z);
		if (zoneToNonWallEncirclers == null)
			zoneToNonWallEncirclers = new HashMap<Zone, Set<Coord>>();
		if (zoneToNonWallEncirclers.containsKey(z))
			return zoneToNonWallEncirclers.get(z);
		final Set<Coord> result = new HashSet<Coord>();
		zoneToNonWallEncirclers.put(z, result);
		final HashSet<Coord> buffer = pool.obtainSC();
		try {
			Zones.externalBorder(z, buffer);
			for (Coord c : buffer) {
				final IMapCell mc = level.getMapCellAt(c);
				if (mc == null)
					continue;
				switch (mc.getMapCellKind()) {
				case WALL:
					continue;
				case CHASM:
				case FLOOR:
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
