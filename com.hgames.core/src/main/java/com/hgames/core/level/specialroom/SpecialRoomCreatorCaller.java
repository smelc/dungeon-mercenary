package com.hgames.core.level.specialroom;

import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.level.AvailableZones;
import com.hgames.core.level.DungeonPrepper;
import com.hgames.core.level.Level;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.set.Sets;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public final class SpecialRoomCreatorCaller {

	public static <I extends ILevelIdentifier, T> /* @Nullable */ List<SpecialRoomCreatorResult<I, T>> create(
			SpecialRoomCreatorInput<I> input, SpecialRoomCreator<I, T> initial) {
		if (initial == null) {
			assert false;
			return null;
		}
		final LinkedList<SpecialRoomCreatorResult<I, T>> acc = Lists.newLinkedList();
		int callIdx = 0;
		final Set<Zone> booked = Sets.newHashSet();
		LinkedList<SpecialRoomCreator<I, T>> prevs = null; /* The creators called before 'creator' */
		SpecialRoomCreator<I, T> creator = initial;
		while (true) {
			assert creator != null;
			final SpecialRoomCreatorResult<I, T> created = create(input, creator, callIdx, booked, acc);
			if (created == null) {
				boolean handled = false;
				SpecialRoomCreator<I, T> failing = creator;
				rollback: while (prevs != null && !prevs.isEmpty() && !handled) {
					if (Global.DEBUG)
						Global.infoLog(Tags.GENERATION, creator + " is failing, about to let predecessor handle it");
					assert failing != null;
					/* Try to recover by calling the previous one */
					final SpecialRoomCreator<I, T> prev = prevs.removeLast();
					assert prev != null;
					/*
					 * Retrieve the last SpecialRoomCreatorResult, which is the one of 'prev';
					 * because we iteratively strip acc upon rollbacking (see below).
					 */
					assert !acc.isEmpty();
					final SpecialRoomCreatorResult<I, T> result = acc.isEmpty() ? null : acc.getLast();
					if (Global.DEBUG)
						Global.infoLog(Tags.GENERATION, "Predecessor is " + prev);
					handled |= prev.handleSuccessorFailure(result, failing);
					if (handled) {
						if (Global.DEBUG)
							Global.infoLog(Tags.GENERATION, "Predecessor (" + prev + ") recovered from the failure.");
						break rollback;
					} else {
						if (Global.DEBUG)
							Global.infoLog(Tags.GENERATION, "Predecessor (" + prev + ") failed");
						/*
						 * 'prev' failed handling the failure, we'll continue with the previous one (if
						 * any)
						 */
						failing = prev;
						if (result.isBooking()) {
							/* Unbook the room */
							assert booked.contains(result.getZone());
							booked.remove(result.getZone());
						}
						/* Remove contribution */
						assert acc.indexOf(result) == acc.size() - 1;
						acc.removeLast();
					}
				}
				if (!handled) {
					/* Failure could not be recovered */
					acc.clear();
				}
				break;
			}
			callIdx++;
			if (!created.hasNextCreator())
				break;
			if (prevs == null)
				prevs = new LinkedList<SpecialRoomCreator<I, T>>();
			prevs.addLast(creator);
			creator = created.getNextCreator();
			assert creator != null;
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
	private static <I extends ILevelIdentifier, T> /* @Nullable */ SpecialRoomCreatorResult<I, T> create(
			SpecialRoomCreatorInput<I> input, SpecialRoomCreator<I, T> creator, int callIdx, Set<Zone> booked,
			List<SpecialRoomCreatorResult<I, T>> acc) {
		SpecialRoomCreatorResult<I, T> result = create0(input, creator, callIdx, booked, true, acc);
		if (result != null)
			return result;
		final Level<I, ?> level = input.getLevel();
		final boolean useWatermark = 0 <= creator.getRoomGeneratorIdentifier(level.getIdentifier());
		if (useWatermark && creator.fallbackToWatermarkLessRooms())
			/* Fallback */
			return create0(input, creator, callIdx, booked, false, acc);
		return null;
	}

	/**
	 * @param booked
	 *            Rooms that will be booked if the creator entirely succeeds
	 *            (they'll effectively be booked by
	 *            {@link #create(SpecialRoomCreatorInput)}'s caller).
	 * @param acc
	 *            Where to contribute results.
	 */
	private static <I extends ILevelIdentifier, T> /* @Nullable */ SpecialRoomCreatorResult<I, T> create0(
			SpecialRoomCreatorInput<I> input, SpecialRoomCreator<I, T> creator, int callIdx, Set<Zone> booked,
			boolean useWatermark, List<SpecialRoomCreatorResult<I, T>> acc) {
		final Level<I, ?> level = input.getLevel();
		final DungeonPrepper dprepper = level.dprepper;
		final int watermark = useWatermark ? creator.getRoomGeneratorIdentifier(level.getIdentifier()) : -1;
		final AvailableZones zones = input.getAvailables();
		final IRNG stable = input.getStableRNG();
		/*
		 * if usesRoomsOrCorridors() holds; 'availables' is either all watermarked rooms
		 * (watermarks being mixed up) or non-watermarked rooms.
		 */
		final List<? extends Zone> availables = creator.usesRoomsOrCorridors()
				? zones.getAvailableRooms(stable, watermark)
				: zones.getAvailableCorridors(stable);

		final int nb = availables.size();
		if (nb == 0)
			return null;

		final int min = creator.minRoomSize();
		final int max = creator.maxRoomSize();
		for (int i = 0; i < nb; i++) {
			final Zone z = availables.get(i);
			if (booked.contains(z))
				/* Booked already */
				continue;
			if (!dprepper.compatibleWatermark(watermark, z))
				continue;
			final int zsz = z.size();
			if (zsz < min || max < zsz)
				continue;
			final SpecialRoomCreatorResult<I, T> result = creator.create(input, z, callIdx);
			if (result != null) {
				acc.add(result);
				booked.add(z);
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
