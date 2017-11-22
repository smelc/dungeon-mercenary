package com.hgames.core.level.specialroom;

import java.util.List;

import com.hgames.rhogue.zone.Zone;

/**
 * The common supertype of implementations of {@link SpecialRoomCreator}.
 * 
 * @author smelC
 * @param <T>
 *            The type of colors.
 */
public abstract class AbstractSpecialRoomCreator<T> implements SpecialRoomCreator<T> {

	/**
	 * @return The minimum room size that this creator requests.
	 */
	protected abstract int minRoomSize();

	/**
	 * @return The maximum room size that this creator requests.
	 */
	protected abstract int maxRoomSize();

	/** @return true if the room's entirety should be redcarpetified */
	protected abstract boolean redCarpetifyZone();

	@Override
	public /* @Nullable */ SpecialRoomCreatorResult<T> create(SpecialRoomCreatorInput input) {
		final SpecialRoomZones zones = input.getAvailables();
		final SpecialRoomZoneRequest request = getSpecialZoneKind();
		final List<? extends Zone> availables = zones.getZones(request);
		final int nb = availables.size();
		final int min = minRoomSize();
		final int max = maxRoomSize();
		for (int i = 0; i < nb; i++) {
			final Zone z = availables.get(i);
			final int zsz = z.size();
			if (zsz < min || max < zsz)
				continue;
			final SpecialRoomCreatorResult<T> result = create(input, z);
			if (result != null) {
				if (redCarpetifyZone())
					result.addRedCarpetZone(z);
				zones.bookZone(request, z);
				return result;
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
	 * @return The created room, or null to continue.
	 */
	protected abstract SpecialRoomCreatorResult<T> create(SpecialRoomCreatorInput input, Zone candidate);

}
