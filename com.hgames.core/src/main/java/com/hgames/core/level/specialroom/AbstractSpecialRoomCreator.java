package com.hgames.core.level.specialroom;

import java.util.Set;

import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.Coord;

/**
 * The common supertype of implementations of {@link SpecialRoomCreator}.
 * 
 * @author smelC
 * @param <T>
 *            The type of colors.
 */
public abstract class AbstractSpecialRoomCreator<I extends ILevelIdentifier, T> implements SpecialRoomCreator<I, T> {

	protected boolean shouldBeRemoved = false;

	protected static final int FST_PRIORITY = 0;
	protected static final int SND_PRIORITY = FST_PRIORITY + 1;
	public static final int NO_PRIORITY = Integer.MAX_VALUE;

	@Override
	public boolean shouldBeRemoved() {
		return shouldBeRemoved;
	}

	@Override
	public final String toString() {
		return getClass().getSimpleName();
	}

	/**
	 * @param input
	 * @param candidate
	 * @return The door's location to create a locked room. It is guaranteed to be
	 *         key-free and to be the only door of {@code candidate}, among other
	 *         things (see implem). Or null.
	 */
	protected static /* @Nullable */ Coord getDoorLocationForSingleDoorRoom(SpecialRoomCreatorInput<?> input,
			Zone candidate) {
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
