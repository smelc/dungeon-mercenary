package com.hgames.core.dm.level.specialroom;

import java.util.List;

import squidpony.squidgrid.zone.Zone;

/**
 * The common supertype of implementations of {@link SpecialRoomCreator}.
 * 
 * @author smelC
 */
public abstract class AbstractSpecialRoomCreator implements SpecialRoomCreator {

	/**
	 * @return The minimum room size that this creator requests.
	 */
	protected abstract int minRoomSize();

	/**
	 * @return The maximum room size that this creator requests.
	 */
	protected abstract int maxRoomSize();

	/**
	 * @return The maximum number of times that the special room created by
	 *         {@code this} may be returned, game-wise.
	 */
	protected abstract int getOccurencesBound();

	/** @return true if the room's entirety should be redcarpetified */
	protected abstract boolean redCarpetifyZone();

	@Override
	public /* @Nullable */ SpecialRoomCreatorResult create(SpecialRoomCreatorInput input) {
		if (getOccurencesBound() <= input.getHistory().count(getSpecialRoomKind()))
			return null;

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
			final SpecialRoomCreatorResult result = create(input, z);
			if (result != null) {
				if (redCarpetifyZone())
					result.addRedCarpetZone(z);
				zones.bookZone(request, z);
				return result;
			}
		}
		return null;
	}

	protected abstract SpecialRoomCreatorResult create(SpecialRoomCreatorInput input, Zone candidate);

}
