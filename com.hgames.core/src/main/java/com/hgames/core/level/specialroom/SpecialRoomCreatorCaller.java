package com.hgames.core.level.specialroom;

import java.util.BitSet;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.level.AvailableZones;
import com.hgames.core.level.DungeonPrepper;
import com.hgames.core.level.Level;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.DungeonGenerator;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public final class SpecialRoomCreatorCaller {

	public static <T> /* @Nullable */ List<SpecialRoomCreatorResult<T>> create(SpecialRoomCreatorInput input,
			SpecialRoomCreator<T> creator) {
		final List<SpecialRoomCreatorResult<T>> acc = Lists.newArrayList();
		int callIdx = 0;
		final BitSet booked = new BitSet();
		while (true) {
			final SpecialRoomCreatorResult<T> created = create(input, creator, callIdx, booked, acc);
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
	private static <T> /* @Nullable */ SpecialRoomCreatorResult<T> create(SpecialRoomCreatorInput input,
			SpecialRoomCreator<T> creator, int callIdx, BitSet booked, List<SpecialRoomCreatorResult<T>> acc) {
		final Level<?> level = input.getLevel();
		final DungeonPrepper dprepper = level.dprepper;
		final /* @Nullable */ DungeonGenerator dgen = dprepper.getDungeonGenerator();
		final int watermark = creator.getRoomGeneratorIdentifier(level.depth);
		if (0 <= watermark && dgen == null)
			/* Relevant watermark, but no DungeonGenerator: cannot do, it's okay */
			return null;

		final AvailableZones zones = input.getAvailables();
		final IRNG stable = input.getStableRNG();
		final List<? extends Zone> availables = creator.usesRoomsOrCorridors()
				? zones.getAvailableRooms(stable, watermark)
				: zones.getAvailableCorridors(stable);

		final int nb = availables.size();
		final int min = creator.minRoomSize();
		final int max = creator.maxRoomSize();
		for (int i = 0; i < nb; i++) {
			if (booked.get(i))
				/* Booked already */
				continue;
			final Zone z = availables.get(i);
			if (!dprepper.compatibleWatermark(watermark, z))
				continue;

			final int zsz = z.size();
			if (zsz < min || max < zsz)
				continue;
			final SpecialRoomCreatorResult<T> result = creator.create(input, z, callIdx);
			if (result != null) {
				acc.add(result);
				booked.set(i);
				return result;
			}
			if (creator.shouldBeRemoved()) {
				if (Global.DEBUG)
					Global.infoLog(Tags.GENERATION, creator.getClass().getSimpleName() + " gives up early on.");
				/* No point continuing */
				return null;
			}
		}
		return null;
	}

}
