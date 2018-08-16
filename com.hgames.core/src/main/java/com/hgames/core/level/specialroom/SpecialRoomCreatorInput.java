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
import com.hgames.core.monster.HMonstersFactory;
import com.hgames.core.monster.HMonstersGenerator;
import com.hgames.core.pool.HPool;
import com.hgames.core.title.HTitle;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Zone;
import com.hgames.rhogue.zone.Zones;

import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public final class SpecialRoomCreatorInput<I extends ILevelIdentifier> {

	private final HTitle<I> title;
	private final HPool pool;

	private final LevelGenerator<I, ?> lg;
	/** The item generator for the level */
	private final IItemGenerator<I> iig;
	private final IRNG stable;
	private final IRNG detail;
	protected final HMonstersFactory mfactory;
	protected final Level<I, ?> level;
	protected final AvailableZones availables;
	protected final Set<Coord> pathBetweenStairs;
	protected /* @Nullable */ LightLevelPlacement<I> placement;
	protected final List<Item> itemsToPutInLevel;

	/** This map is mutated externally */
	protected /* @Nullable */ EnumMap<SpecialRoomKind, ? extends List<? extends SpecialRoomCreatorResult<I, ?>>> generateds;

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
	public SpecialRoomCreatorInput(HTitle<I> title, HPool pool, LevelGenerator<I, ?> lg, IItemGenerator<I> iig,
			IRNG stable, IRNG detail,
			Level<I, ?> level, Set<Coord> pathBetweenStairs, AvailableZones availables, List<Item> items,
			/* @Nullable */ EnumMap<SpecialRoomKind, ? extends List<? extends SpecialRoomCreatorResult<I, ?>>> generateds) {
		this.title = title;
		this.pool = pool;
		this.lg = lg;
		this.iig = iig;
		this.stable = stable;
		this.detail = detail;
		this.mfactory = title.getHatchery();
		this.level = level;
		this.pathBetweenStairs = pathBetweenStairs;
		this.availables = availables;
		this.itemsToPutInLevel = items;
		this.generateds = generateds;
	}

	public final AvailableZones getAvailables() {
		return availables;
	}

	public IItemGenerator<I> getItemGenerator() {
		return iig;
	}

	/**
	 * @return Rooms generated so far, for {@link SpecialRoomKind kinds} that
	 *         require {@link SpecialRoomKind#trackGeneratedRooms() it}.
	 */
	public Map<SpecialRoomKind, ? extends List<? extends SpecialRoomCreatorResult<I, ?>>> getGenerateds() {
		if (generateds == null)
			return Collections.emptyMap();
		else
			return generateds;
	}

	public Level<I, ?> getLevel() {
		return level;
	}

	public HMonstersFactory getMonstersFactory() {
		return mfactory;
	}

	public HMonstersGenerator<I> getMonstersGenerator() {
		return lg.getMonsterGenerator();
	}

	public final Set<Coord> getPathBetweenStairs() {
		return pathBetweenStairs;
	}

	public LightLevelPlacement<I> getPlacement() {
		if (placement == null)
			placement = new LightLevelPlacement<I>(level, null, stable, detail);
		return placement;
	}

	public HPool getPool() {
		return pool;
	}

	public IRNG getStableRNG() {
		return stable;
	}

	public HTitle<I> getTitle() {
		return title;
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
