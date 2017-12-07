package com.hgames.core.level.specialroom;

import java.util.BitSet;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.zone.Zone;

/**
 * The common supertype of implementations of {@link SpecialRoomCreator}.
 * 
 * @author smelC
 * @param <T>
 *            The type of colors.
 */
public abstract class AbstractSpecialRoomCreator<T> implements SpecialRoomCreator<T> {

	protected boolean shouldBeRemoved = false;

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
		final SpecialRoomZones zones = input.getAvailables();
		final SpecialRoomZoneRequest request = getSpecialZoneKind();
		final List<? extends Zone> availables = zones.getZones(request);
		final int nb = availables.size();
		final int min = minRoomSize();
		final int max = maxRoomSize();
		for (int i = 0; i < nb; i++) {
			if (booked.get(i))
				/* Booked already */
				continue;
			final Zone z = availables.get(i);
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
}
