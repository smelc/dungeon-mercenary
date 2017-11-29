package com.hgames.core.level.specialroom;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.Dungeon;
import com.hgames.rhogue.zone.Zone;
import com.hgames.rhogue.zone.Zones;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class SpecialRoomZones {

	/* These lists must be mutable if non empty */

	/** Rooms that come straight from {@link Dungeon#getRooms()}. */
	protected final List<Zone> classicals;
	/** Corridors that come straight from {@link Dungeon#getCorridors()}. */
	protected final List<Zone> corridors;
	protected final boolean needCorridors;

	public SpecialRoomZones(Dungeon dungeon, boolean needClassical, boolean needCorridors) {
		this.classicals = needClassical ? new ArrayList<Zone>(dungeon.getRooms()) : Collections.<Zone>emptyList();
		this.corridors = needCorridors ? new ArrayList<Zone>(dungeon.getCorridors()) : Collections.<Zone>emptyList();
		this.needCorridors = needCorridors;
	}

	public boolean contains(Zone z) {
		return classicals.contains(z) || corridors.contains(z);
	}

	public boolean isEmpty() {
		return classicals.isEmpty() && corridors.isEmpty();
	}

	public List<? extends Zone> getZones(SpecialRoomZoneRequest request) {
		switch (request) {
		case CLASSICAL:
			return classicals;
		case CORRIDOR:
			return corridors;
		}
		throw Utils.newUnmatchedISE(request);
	}

	@Deprecated
	public boolean bookZone(SpecialRoomZoneRequest request, Zone chosen) {
		switch (request) {
		case CLASSICAL:
			return classicals.remove(chosen);
		case CORRIDOR:
			return corridors.remove(chosen);
		}
		throw Utils.newUnmatchedISE(request);
	}

	public boolean bookZone(Zone zone) {
		boolean rmed = classicals.remove(zone);
		if (needCorridors && !rmed)
			rmed |= corridors.remove(zone);
		return rmed;
	}

	public void removeZonesAdjacentTo(Coord c) {
		removeAdjacentTo(classicals, c);
		removeAdjacentTo(corridors, c);
	}

	public void dispose() {
		classicals.clear();
		corridors.clear();
	}

	private void removeAdjacentTo(Collection<? extends Zone> zones, Coord c) {
		final Iterator<? extends Zone> it = zones.iterator();
		while (it.hasNext()) {
			final Zone next = it.next();
			if (Zones.isAdjacentTo(next, c)) {
				if (Global.DEBUG)
					Global.infoLog(Tags.GENERATION, "Removed zone (" + next
							+ ") from candidates because it is adjacent to start or exit (" + c + ")");
				it.remove();
			}
		}
	}

}
