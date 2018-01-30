package com.hgames.core.level.specialroom.treasurechoiceroom;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.ItemOrTrap;
import com.hgames.core.Utils;
import com.hgames.core.dungeonmercenary.DMLevelGenerator;
import com.hgames.core.dungeonmercenary.DMMapGenerator;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.item.IItemGenerator;
import com.hgames.core.item.Item;
import com.hgames.core.item.misc.Key;
import com.hgames.core.level.IEventHandler;
import com.hgames.core.level.Level;
import com.hgames.core.level.LightLevelPlacement;
import com.hgames.core.level.QuestKind;
import com.hgames.core.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.core.level.specialroom.SpecialRoomZoneRequest;
import com.hgames.core.pool.HPool;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.Dungeon;
import com.hgames.rhogue.generation.map.Dungeons;
import com.hgames.rhogue.zone.DirectionsZone;
import com.hgames.rhogue.zone.ListZone;
import com.hgames.rhogue.zone.Zone;
import com.hgames.rhogue.zone.Zones;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 * @param <T>
 *            The type of colors
 */
public class TreasureChoiceRoomCreator<T> extends AbstractSpecialRoomCreator<T> {

	public static final int MIN_SIDE_SIZE = 3;
	public static final int MAX_SIDE_SIZE = 5;

	public TreasureChoiceRoomCreator() {

	}

	@Override
	public QuestKind getQuestKind() {
		return QuestKind.TREASURE_CHOICE_ROOM;
	}

	@Override
	public SpecialRoomKind getSpecialRoomKind() {
		return SpecialRoomKind.TREASURE_CHOICE_ROOM;
	}

	@Override
	public SpecialRoomZoneRequest getSpecialZoneKind() {
		return SpecialRoomZoneRequest.CLASSICAL;
	}

	@Override
	public int minRoomSize() {
		return MIN_SIDE_SIZE * MIN_SIDE_SIZE;
	}

	@Override
	public int maxRoomSize() {
		return MAX_SIDE_SIZE * MAX_SIDE_SIZE;
	}

	@Override
	public int priority() {
		return 0;
	}

	@Override
	public int getRoomGeneratorIdentifier(int depth) {
		return shouldCloseDoor(depth) ? DMMapGenerator.LOCKED_TREASURE_CHOICE_ROOM : -1;
	}

	@Override
	protected /* @Nullable */ SpecialRoomCreatorResult<T> create(SpecialRoomCreatorInput input, Zone candidate,
			int callIdx) {
		assert callIdx == 0;
		final Level<?> level = input.getLevel();
		final boolean shouldCloseDoors = shouldCloseDoor(level.depth);
		final IDoor doorToLock; // non-null if a single door that should be locked
		final Coord doorLocation;
		if (shouldCloseDoors) {
			if (!input.isWallDoorEncircled(candidate))
				return null;
			final Set<Coord> encirclingDoors = input.getEncirclingDoors(candidate);
			if (encirclingDoors.size() != 1)
				/* We require exactly one door */
				return null;
			final Coord c = encirclingDoors.iterator().next();
			doorToLock = UnsafeMapCell.getDoor(level.getMapCellAt(c));
			doorLocation = c;
			assert doorToLock != null;
			if (doorToLock.requiresKey())
				/* Door has a key already, we cannot use it */
				return null;
			if (input.getPathBetweenStairs().contains(doorLocation))
				/*
				 * Do not lock it. There should be no need to check the room, since it has only
				 * 1 door.
				 */
				return null;
		} else {
			if (!input.isWallDoorEncircled(candidate))
				return null;
			doorLocation = null;
			doorToLock = null;
		}
		final RNG stable = input.getStableRNG();
		final LightLevelPlacement placement = input.getPlacement();
		final Set<Coord> ccenters;
		final List<Item> itemsInTheRoomAlready = new ArrayList<Item>();
		addItems(level, candidate, itemsInTheRoomAlready);
		{
			ccenters = new HashSet<Coord>();
			findItemsLocations(stable, placement, level, candidate, ccenters, itemsInTheRoomAlready.size());
			if (ccenters.size() <= 1)
				/* Failure */
				return null;
		}
		/* Nothing can stop us now */
		placement.removeBarrels(candidate, false);
		final int nbir = placement.removeItems(candidate, false);
		assert nbir == itemsInTheRoomAlready.size();
		final int nbc = ccenters.size();
		assert itemsInTheRoomAlready.size() <= nbc;
		final int itemsToGenerate = nbc - itemsInTheRoomAlready.size();
		assert 0 <= itemsToGenerate;
		final List<Item> items = new ArrayList<Item>(nbc);
		final int nbr = placement.removeItems(candidate, false);
		assert nbr == nbir;
		items.addAll(itemsInTheRoomAlready);
		if (0 < itemsToGenerate) {
			final IItemGenerator iig = input.getItemGenerator();
			items.addAll(iig.getTreasureRooms(stable, itemsToGenerate, level.depth));
		}
		int i = 0;
		for (Coord center : ccenters) {
			final Item item = items.get(i++);
			final boolean placed = putItem(level, placement, center, item);
			assert placed;
		}
		final Zone redCarpet = buildRedCarpetZone(candidate, ccenters);
		final IEventHandler<T> handler = new TreasureChoiceRoomStepEffect<T>(redCarpet, ccenters);
		final SpecialRoomCreatorResult<T> result = new SpecialRoomCreatorResult<T>(candidate, true, false, handler,
				false);
		result.addRedCarpetZone(redCarpet);
		if (doorToLock != null) {
			assert doorLocation != null;
			final Key key = new Key(level.depth);
			doorToLock.setKey(key);
			result.addItemToPutRandomlyInLevel(key);
			result.addLockedDoor(doorLocation);
			if (Global.DEBUG)
				Global.infoLog(Tags.GENERATION, "Locked a door for a " + getSpecialRoomKind() + " room");
		}
		return result;
	}

	private boolean shouldCloseDoor(int depth) {
		return DMLevelGenerator.CLOSED_CHOICE_TREASURE_ROOMS_DEPTH <= depth;
	}

	private boolean putItem(Level<?> level, LightLevelPlacement placement, Coord c, Item item) {
		final IMapCell mc = level.getMapCellAt(c.x, c.y);
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			assert false;
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			if (floor.hasAttribute(FloorAttribute.BARREL))
				floor.removeBarrel();
			return placement.placeItem(c, item, false);
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/**
	 * @param buffer
	 *            Where to record position of items.
	 */
	private void findItemsLocations(RNG stable, LightLevelPlacement placement, Level<?> level, Zone candidate,
			Set<Coord> buffer, int itemsInTheRoomAlready) {
		final Dungeon dungeon = level.getMapService().getDungeon();
		final ArrayList<Coord> shuffle = new ArrayList<Coord>(candidate.size());
		stable.shuffle(candidate.getAll(), shuffle);
		shuffle.removeAll(Dungeons.getDoorways(dungeon, candidate, null, false));
		final int sz = shuffle.size();
		final int howManyItems = Math.max(itemsInTheRoomAlready, getHowManyItems(stable, candidate));
		for (int i = 0; i < sz; i++) {
			final Coord c = shuffle.get(i);
			assert !buffer.contains(c);
			if (placement.placeItem(c, null, true) && !hasAdjacent(buffer, c) && !cardinalToDoor(level, c)
					&& 3 <= zoneAdjacency(level, c, candidate)) {
				buffer.add(c);
				if (buffer.size() == howManyItems)
					/* Success */
					return;
			}
		}
		/* Failure */
		buffer.clear();
	}

	@SuppressWarnings("unused")
	private /* @Nullable */ List<DirectionsZone> findItemsZones(RNG stable, HPool pool, Level<?> level,
			Zone candidate) {
		final Direction[] dirs = new Direction[3];
		fillWithAllExceptOne(stable, dirs, Direction.DIAGONALS);
		List<DirectionsZone> result = findItemsZones0(pool, level, candidate, dirs);
		if (!acceptableItemsZones(result)) {
			fillWithAllExceptOne(stable, dirs, Direction.CARDINALS);
			result = findItemsZones0(pool, level, candidate, dirs);
		}
		return acceptableItemsZones(result) ? result : null;
	}

	private /* @Nullable */ List<DirectionsZone> findItemsZones0(HPool pool, Level<?> level, Zone candidate,
			Direction[] dirs) {
		final List<DirectionsZone> result = new ArrayList<DirectionsZone>();
		final HashSet<Coord> buffer = pool.obtainSC();
		try {
			nextDir: for (Direction dir : dirs) {
				final Set<Coord> corner = Zones.getCorner(candidate, dir, buffer);
				for (Coord inCorner : corner) {
					if (!acceptableCenter(level, inCorner))
						continue;
					final DirectionsZone zone = circleAroundItem(level, inCorner);
					if (zone != null && !Zones.anyIntersectsWith(result, zone)) {
						result.add(zone);
						continue nextDir;
					}
				}
			}
		} finally {
			pool.freeSC(buffer);
		}
		return result;
	}

	/** Adds to {@code acc} all items in {@code zone}. */
	private static void addItems(Level<?> level, Zone zone, List<Item> acc) {
		final List<Coord> coords = zone.getAll();
		final int nbc = coords.size();
		for (int i = 0; i < nbc; i++) {
			final Coord c = coords.get(i);
			final IMapCell mc = level.getMapCellAt(c);
			if (mc == null) {
				assert false;
				continue;
			}
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				continue;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				final ItemOrTrap iot = floor.getOnFloor();
				if (iot != null && iot.isItem())
					acc.add((Item) iot);
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
	}

	/**
	 * @param c
	 * @param candidate
	 * @return The number of floor neighbors of {@code c} that are in
	 *         {@code candidate} + the number of chasm neighbors (where being in
	 *         {@code candidate} doesn't matter).
	 */
	private static int zoneAdjacency(Level<?> level, Coord c, Zone candidate) {
		int result = 0;
		for (Direction dir : Direction.OUTWARDS) {
			final Coord d = c.translate(dir);
			final IMapCell mc = level.getMapCellAt(d);
			if (mc == null)
				continue;
			switch (mc.getMapCellKind()) {
			case FLOOR:
				if (!candidate.contains(d))
					continue;
				//$FALL-THROUGH$
			case CHASM:
				result++;
				continue;
			case WALL:
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
		return result;
	}

	private static boolean cardinalToDoor(Level<?> level, Coord c) {
		for (Direction dir : Direction.CARDINALS) {
			final IMapCell mc = level.getMapCellAt(c.x + dir.deltaX, c.y + dir.deltaY);
			if (mc == null)
				continue;
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				continue;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				if (floor.hasAttribute(FloorAttribute.DOOR))
					return true;
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
		return false;
	}

	private static Zone buildRedCarpetZone(Zone candidate, Set<Coord> items) {
		final List<Coord> all = candidate.getAll();
		final int nba = all.size();
		final List<Coord> redCarpet = new ArrayList<Coord>(Math.max(0, nba - items.size()));
		for (int i = 0; i < nba; i++) {
			final Coord c = all.get(i);
			if (!items.contains(c))
				redCarpet.add(c);
		}
		return new ListZone(redCarpet);
	}

	private static int getHowManyItems(RNG stable, Zone candidate) {
		final int sz = candidate.size();
		final int base = sz <= 10 ? 1 : (sz <= 20 ? 2 : 3);
		return base + stable.nextInt(3);
	}

	private static DirectionsZone circleAroundItem(Level<?> level, Coord inCorner) {
		final EnumSet<Direction> dirs = EnumSet.noneOf(Direction.class);
		for (Direction out : Direction.OUTWARDS) {
			final Coord c = inCorner.translate(out);
			final IMapCell mc = level.getMapCellAt(c.x, c.y);
			if (mc == null)
				continue;
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				continue;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				if (floor.hasAnyAttribute() || floor.getLiquidOrPlant() != null)
					continue;
				dirs.add(out);
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
		return dirs.size() <= 2 ? null : new DirectionsZone(inCorner, dirs, false);
	}

	private static boolean acceptableCenter(Level<?> level, Coord inCorner) {
		for (Direction dir : Direction.CARDINALS) {
			final IMapCell mc = level.getMapCellAt(inCorner.x + dir.deltaX, inCorner.y + dir.deltaY);
			if (mc == null)
				continue;
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				continue;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				if (floor.hasAttribute(FloorAttribute.DOOR))
					return false;
				continue;
			}
		}
		return true;
	}

	private static boolean acceptableItemsZones(List<? extends Zone> zones) {
		return zones != null && 2 <= zones.size();
	}

	private static void fillWithAllExceptOne(RNG stable, Direction[] buf, Direction[] avail) {
		assert avail.length - buf.length == 1;
		final int skipped = stable.nextInt(avail.length);
		for (int i = 0; i < avail.length; i++) {
			if (i < skipped)
				buf[i] = avail[i];
			else if (i == skipped)
				continue;
			else
				buf[i - 1] = avail[i];
		}
		assert !Utils.hasNull(buf);
	}

	private static boolean hasAdjacent(Collection<Coord> collection, Coord c) {
		for (Coord d : collection) {
			if (d.isAdjacent(c))
				return true;
		}
		return false;
	}
}
