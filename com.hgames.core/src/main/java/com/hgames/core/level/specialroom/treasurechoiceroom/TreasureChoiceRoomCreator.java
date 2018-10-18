package com.hgames.core.level.specialroom.treasurechoiceroom;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.ItemOrTrap;
import com.hgames.core.Utils;
import com.hgames.core.dungeonmercenary.DMLevelGenerator;
import com.hgames.core.generation.SkeletalMapGenerator;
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
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.core.level.specialroom.statuesguardeditem.StatuesGuardedItemCreator;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.dungeon.Dungeon;
import com.hgames.rhogue.generation.map.dungeon.Dungeons;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;
import com.hgames.rhogue.zone.ListZone;
import com.hgames.rhogue.zone.Rectangle;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 * @param <T>
 *            The type of colors
 */
public class TreasureChoiceRoomCreator<I extends ILevelIdentifier, T> extends AbstractSpecialRoomCreator<I, T> {

	public static final int MIN_SIDE_SIZE = 3;
	public static final int MAX_SIDE_SIZE = 5;

	/** The key, if any */
	private /* @Nullable */ Key<I> key;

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
	public boolean usesRoomsOrCorridors() {
		return true;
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
	public int getRoomGeneratorIdentifier(I depth) {
		return shouldCloseDoor(depth) ? SkeletalMapGenerator.LOCKED_TREASURE_CHOICE_ROOM : -1;
	}

	@Override
	public boolean fallbackToWatermarkLessRooms() {
		return false;
	}

	@Override
	public /* @Nullable */ SpecialRoomCreatorResult<I, T> create(SpecialRoomCreatorInput<I> input, Zone candidate,
			int callIdx) {
		assert callIdx == 0;
		final Level<I, ?> level = input.getLevel();
		final boolean shouldCloseDoors = shouldCloseDoor(level.getIdentifier());
		final IDoor doorToLock; // non-null if a single door that should be locked
		final Coord doorLocation;
		if (shouldCloseDoors) {
			doorLocation = AbstractSpecialRoomCreator.getDoorLocationForSingleDoorRoom(input, candidate);
			if (doorLocation == null)
				return null;
			doorToLock = UnsafeMapCell.getDoor(level.getMapCellAt(doorLocation));
			if (doorToLock == null || doorToLock.requiresKey()) {
				assert false;
				return null;
			}
			assert !input.getPathBetweenStairs().contains(doorLocation);
		} else {
			if (!input.isWallDoorEncircled(candidate))
				return null;
			doorLocation = null;
			doorToLock = null;
		}
		final IRNG stable = input.getStableRNG();
		final LightLevelPlacement<I> placement = input.getPlacement();
		final Set<Coord> ccenters;
		final List<Item> itemsInTheRoomAlready = new ArrayList<Item>();
		assert itemsInTheRoomAlready.isEmpty() : "There should be no item yet in an available room";
		addItems(level, candidate, itemsInTheRoomAlready);
		{
			ccenters = new HashSet<Coord>();
			findItemsLocations(stable, placement, level, candidate, ccenters, itemsInTheRoomAlready.size(), 4);
			if (ccenters.size() <= 1)
				/* Failure */
				return null;
		}
		/* Nothing can stop us now */
		final int nbbr = placement.removeBarrels(candidate, false);
		assert 0 == nbbr : "There should be no barrel yet in an available room";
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
			final IItemGenerator<I> iig = input.getItemGenerator();
			items.addAll(iig.getTreasureRooms(stable, itemsToGenerate, level.getIdentifier()));
		}
		int i = 0;
		for (Coord center : ccenters) {
			final Item item = items.get(i++);
			final boolean placed = putItem(level, placement, center, item);
			assert placed;
		}
		final Zone redCarpet = buildRedCarpetZone(candidate, ccenters);
		final IEventHandler<I, T> handler = new TreasureChoiceRoomStepEffect<I, T>(redCarpet, ccenters);
		final SpecialRoomCreatorResult<I, T> result = new SpecialRoomCreatorResult<I, T>(candidate, true, false, handler,
				null);
		result.addRedCarpetZone(redCarpet);
		if (doorToLock != null) {
			assert doorLocation != null;
			assert key == null;
			key = new Key<I>(level.getIdentifier());
			doorToLock.setKey(key);
			result.addLockedDoor(doorLocation);
			if (Global.DEBUG)
				Global.infoLog(Tags.GENERATION, "Locked a door for a " + getSpecialRoomKind() + " room");
			if (stable.nextInt(20) == 0) {
				/* 5% chance, put the key between 4 statues */
				final SpecialRoomCreator<I, T> next = StatuesGuardedItemCreator.createForGuardingKey(key);
				result.setNextCreator(next);
			} else {
				/* We may also fallback in this case in handleSuccessorFailure (A) */
				result.addItemToPutRandomlyInLevel(key);
			}
		}
		result.addForbiddenZonePlacement(candidate);
		return result;
	}

	@Override
	public boolean handleSuccessorFailure(SpecialRoomCreatorResult<I, T> result, SpecialRoomCreator<I, T> failingSuccessor) {
		if (!(failingSuccessor instanceof StatuesGuardedItemCreator)) {
			assert false;
			return false;
		}
		if (key == null) {
			assert false;
			return false;
		}
		/*
		 * We tried to put the key between 4 statues, but it could not be done. That's
		 * okay, we'll put it randomly in the level. (A)
		 */
		result.addItemToPutRandomlyInLevel(key);
		return true;
	}

	private boolean shouldCloseDoor(I depth_) {
		// (UNSAFE-LID)
		final IntegerLevelIdentifier depth = (IntegerLevelIdentifier) depth_;
		return DMLevelGenerator.CLOSED_CHOICE_TREASURE_ROOMS_DEPTH <= depth.getDepth().intValue();
	}

	private boolean putItem(Level<I, ?> level, LightLevelPlacement<I> placement, Coord c, Item item) {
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
	private void findItemsLocations(IRNG stable, LightLevelPlacement<I> placement, Level<I, ?> level, Zone candidate,
			Set<Coord> buffer, int itemsInTheRoomAlready, int remainingTrials) {
		assert buffer.isEmpty();
		assert 0 <= remainingTrials;
		final Dungeon dungeon = level.getMapService().getDungeon();
		final List<Coord> shuffle;
		if (0 == remainingTrials) {
			/* Last chance, try a less random algorithm, that has more chances to succeed */
			final Rectangle rect;
			if (candidate instanceof Rectangle)
				rect = (Rectangle) candidate;
			else if (candidate.getDelegate() instanceof Rectangle)
				rect = (Rectangle) candidate.getDelegate();
			else
				/* Failure */
				return;
			shuffle = new ArrayList<Coord>(Direction.DIAGONALS.length);
			for (Direction dir : Direction.DIAGONALS)
				shuffle.add(Rectangle.Utils.getCorner(rect, dir));
			stable.shuffleInPlace(shuffle);
		} else {
			shuffle = candidate.getAll(true);
			stable.shuffleInPlace(shuffle);
		}
		shuffle.removeAll(Dungeons.getDoorways(dungeon, candidate, null, false));
		final int sz = shuffle.size();
		final int howManyItems = Math.max(itemsInTheRoomAlready, getHowManyItems(stable, candidate));
		for (int i = 0; i < sz; i++) {
			final Coord c = shuffle.get(i);
			assert !buffer.contains(c);
			final IMapCell mc = level.getMapCellAt(c);
			assert !UnsafeMapCell.hasItem(mc) : "There should be no item yet in an available room";
			assert !UnsafeMapCell.hasWalker(mc) : "There should be no monster yet in an available room";
			if (placement.placeItem(c, null, true) && !hasAdjacent(buffer, c) && !cardinalToDoor(level, c)
					&& 3 <= zoneAdjacency(level, c, candidate)) {
				buffer.add(c);
				if (buffer.size() == howManyItems)
					/* Done */
					return;
			}
		}
		if (1 < buffer.size())
			/* More than 1 item: success. Not as many items as expected, but not bad. */
			return;
		/* Failure */
		buffer.clear();
		if (0 < remainingTrials) {
			/* Try a different shuffle */
			findItemsLocations(stable, placement, level, candidate, buffer, itemsInTheRoomAlready, remainingTrials - 1);
		}
	}

	/** Adds to {@code acc} all items in {@code zone}. */
	private static void addItems(Level<?, ?> level, Zone zone, List<Item> acc) {
		final List<Coord> coords = zone.getAll(false);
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
	private static int zoneAdjacency(Level<?, ?> level, Coord c, Zone candidate) {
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

	private static boolean cardinalToDoor(Level<?, ?> level, Coord c) {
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
		final List<Coord> all = candidate.getAll(false);
		final int nba = all.size();
		final List<Coord> redCarpet = new ArrayList<Coord>(Math.max(0, nba - items.size()));
		for (int i = 0; i < nba; i++) {
			final Coord c = all.get(i);
			if (!items.contains(c))
				redCarpet.add(c);
		}
		return new ListZone(redCarpet);
	}

	private static int getHowManyItems(IRNG stable, Zone candidate) {
		final int sz = candidate.size();
		final int base = sz <= 10 ? 2 : (sz <= 20 ? 3 : 4);
		final int result = base + stable.nextInt(3);
		assert 1 < result; // because we want a choice :-)
		return result;
	}

	private static boolean hasAdjacent(Collection<Coord> collection, Coord c) {
		for (Coord d : collection) {
			if (d.isAdjacent(c))
				return true;
		}
		return false;
	}
}
