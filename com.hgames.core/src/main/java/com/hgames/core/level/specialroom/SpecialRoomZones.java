package com.hgames.core.level.specialroom;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.pool.HPool;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.Dungeon;
import com.hgames.rhogue.zone.Zones;

import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class SpecialRoomZones {

	/* These lists must be mutable if non empty */

	protected final List<Zone> classicals;
	protected final List<Zone> corridors;
	protected final boolean needCorridors;

	public SpecialRoomZones(Dungeon dungeon, boolean needClassical, boolean needCorridors) {
		this.classicals = needClassical ? new ArrayList<Zone>(dungeon.getRooms()) : Collections.<Zone> emptyList();
		this.corridors = needCorridors ? new ArrayList<Zone>(dungeon.getCorridors()) : Collections.<Zone> emptyList();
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

	public boolean bookZone(SpecialRoomZoneRequest request, Zone chosen) {
		switch (request) {
		case CLASSICAL:
			return classicals.remove(chosen);
		case CORRIDOR:
			return corridors.remove(chosen);
		}
		throw Utils.newUnmatchedISE(request);
	}

	public void removeZone(Zone zone) {
		final boolean rmed = classicals.remove(zone);
		if (needCorridors && !rmed)
			corridors.remove(zone);
	}

	public void removeZonesAdjacentTo(Coord c) {
		removeAdjacentTo(classicals, c);
		removeAdjacentTo(corridors, c);
	}

	public void dispose(HPool pool) {
		if (needCorridors)
			pool.freeALZ((ArrayList<Zone>) corridors);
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
