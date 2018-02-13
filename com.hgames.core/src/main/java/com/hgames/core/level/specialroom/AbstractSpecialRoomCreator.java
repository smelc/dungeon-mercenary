package com.hgames.core.level.specialroom;

import java.util.BitSet;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.level.AvailableZones;
import com.hgames.core.level.DungeonPrepper;
import com.hgames.core.level.Level;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.DungeonGenerator;
import com.hgames.rhogue.generation.map.rgenerator.DelegatingRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.IRoomGenerator;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * The common supertype of implementations of {@link SpecialRoomCreator}.
 * 
 * @author smelC
 * @param <T>
 *            The type of colors.
 */
public abstract class AbstractSpecialRoomCreator<T> implements SpecialRoomCreator<T> {

	protected boolean shouldBeRemoved = false;

	protected static final int FST_PRIORITY = 0;
	protected static final int SND_PRIORITY = FST_PRIORITY + 1;
	protected static final int NO_PRIORITY = Integer.MAX_VALUE;

	/**
	 * @return The minimum room size that this creator requests.
	 */
	protected abstract int minRoomSize();

	/**
	 * @return The maximum room size that this creator requests.
	 */
	protected abstract int maxRoomSize();

	@Override
	public final /* @Nullable */ List<SpecialRoomCreatorResult<T>> create(SpecialRoomCreatorInput input) {
		final List<SpecialRoomCreatorResult<T>> acc = Lists.newArrayList();
		int callIdx = 0;
		final BitSet booked = new BitSet();
		while (true) {
			final SpecialRoomCreatorResult<T> created = create(input, callIdx, booked, acc);
			if (created == null) {
				/*
				 * If 0 < callIdx; this means a quest required multiple rooms and failed at some
				 * > 0 room.
				 */
				acc.clear();
				break;
			}
			callIdx++;
			if (!created.requiresAnotherRoom())
				break;
		}
		if (acc.isEmpty())
			return null;
		else
			return acc;
	}

	/**
	 * @param booked
	 *            Rooms that will be booked if the creator entirely succeeds
	 *            (they'll effectively be booked by
	 *            {@link #create(SpecialRoomCreatorInput)}'s caller).
	 * @param acc
	 *            Where to contribute results.
	 */
	private /* @Nullable */ SpecialRoomCreatorResult<T> create(SpecialRoomCreatorInput input, int callIdx,
			BitSet booked, List<SpecialRoomCreatorResult<T>> acc) {
		final Level<?> level = input.getLevel();
		final DungeonPrepper dprepper = level.dprepper;
		final /* @Nullable */ DungeonGenerator dgen = dprepper.getDungeonGenerator();
		final int watermark = getRoomGeneratorIdentifier(level.depth);
		if (0 <= watermark && dgen == null)
			/* Relevant watermark, but no DungeonGenerator: cannot do, it's okay */
			return null;

		final AvailableZones zones = input.getAvailables();
		final RNG stable = input.getStableRNG();
		final List<? extends Zone> availables = usesRoomsOrCorridors() ? zones.getAvailableRooms(stable, watermark)
				: zones.getAvailableCorridors(stable);

		final int nb = availables.size();
		final int min = minRoomSize();
		final int max = maxRoomSize();
		for (int i = 0; i < nb; i++) {
			if (booked.get(i))
				/* Booked already */
				continue;
			final Zone z = availables.get(i);
			if (0 <= watermark) {
				/* Room creator specifies a watermark, fancy! */
				assert dgen != null;
				final IRoomGenerator rg = dgen.getRoomGenerator(z);
				if (rg == null)
					/* 'z' is a corridor, for which there's no room generator */
					continue;
				if (!(rg instanceof DelegatingRoomGenerator))
					/* A watermark is specified, but this room has none. */
					continue;
				final DelegatingRoomGenerator drg = (DelegatingRoomGenerator) rg;
				if (drg.getIdentifier() != watermark)
					/* Watermark is not the searched one */
					continue;
			} else {
				/* Room creator doesn't specify a watermark */
				final IRoomGenerator rg = dgen.getRoomGenerator(z);
				if (rg instanceof DelegatingRoomGenerator)
					/* Room creator specifies no watermark, but room has one. Do not use it */
					continue;
			}

			final int zsz = z.size();
			if (zsz < min || max < zsz)
				continue;
			final SpecialRoomCreatorResult<T> result = create(input, z, callIdx);
			if (result != null) {
				acc.add(result);
				booked.set(i);
				return result;
			}
			if (shouldBeRemoved()) {
				if (Global.DEBUG)
					Global.infoLog(Tags.GENERATION, getClass().getSimpleName() + " gives up early on.");
				/* No point continuing */
				return null;
			}
		}
		return null;
	}

	/**
	 * This method is iteratively called, on all rooms provided by {@code input},
	 * that fits {@code this}'s constraints
	 * 
	 * @param input
	 * @param candidate
	 *            A room that fits {@code this}' constraints
	 * @param callIdx
	 *            The index of the call. 0 at first, then 1 if a room is returned
	 *            and {@link SpecialRoomCreatorResult#requiresAnotherRoom()} holds,
	 *            etc.
	 * @return The created room, or null to continue.
	 */
	protected abstract SpecialRoomCreatorResult<T> create(SpecialRoomCreatorInput input, Zone candidate, int callIdx);

	/**
	 * @return Whether this creator should be removed. Some creators remark early on
	 *         that they aren't fitted for the current level and use this to avoid
	 *         useless search.
	 */
	protected boolean shouldBeRemoved() {
		return shouldBeRemoved;
	}

	/**
	 * @param input
	 * @param candidate
	 * @return The door's location to create a locked room. It is guaranteed to be
	 *         key-free and to be the only door of {@code candidate}, among other
	 *         things (see implem). Or null.
	 */
	protected static /* @Nullable */ Coord getDoorLocationForLockedRoom(SpecialRoomCreatorInput input, Zone candidate) {
		final Coord doorLocation;
		if (!input.isWallDoorEncircled(candidate))
			return null;
		final Set<Coord> encirclingDoors = input.getEncirclingDoors(candidate);
		if (encirclingDoors.size() != 1)
			/* We require exactly one door */
			return null;
		final Coord c = encirclingDoors.iterator().next();
		final IDoor doorToLock = UnsafeMapCell.getDoor(input.getLevel().getMapCellAt(c));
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
		return doorLocation;
	}
}
