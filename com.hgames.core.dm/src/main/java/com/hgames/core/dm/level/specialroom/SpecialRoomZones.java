package com.hgames.core.dm.level.specialroom;

import static squidpony.SquidTags.GENERATION;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.level.MapGenerator.RawMap;
import com.hgames.core.dm.level.ZOIComputer;
import com.hgames.core.dm.pool.HPool;
import com.hgames.rhogue.generation.corridor.Corridors;
import com.hgames.rhogue.zone.Zones;

import squidpony.squidgrid.zone.ListZone;
import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class SpecialRoomZones {

	/* These lists must be mutable if non empty */

	/** Zones computed by ZOI */
	protected final List<ListZone> classicals;
	protected final List<Zone> corridors;
	protected final boolean needCorridors;

	public SpecialRoomZones(HPool pool, ZOIComputer zoi, RawMap gmap, boolean needClassical,
			boolean needCorridors) {
		/* zoi.getSpecialRooms returns a frrsh list */
		this.classicals = needClassical ? zoi.getSpecialRooms() : Collections.<ListZone> emptyList();
		this.needCorridors = needCorridors;
		if (needCorridors) {
			this.corridors = pool.obtainALZ();
			final Corridors gcorridors = gmap.getCorridors();
			this.corridors.addAll(gcorridors.getAll());
			/*
			 * We remove corridors from classical rooms, as they may not be
			 * disjoint.
			 */
			if (needClassical) {
				final HashSet<Coord> fatSet = pool.obtainSC();
				gcorridors.getFatSet(fatSet);
				for (ListZone classical : classicals)
					classical.getState().removeAll(fatSet);
				pool.freeSC(fatSet);
			}
		} else {
			this.corridors = Collections.emptyList();
		}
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
					Global.infoLog(GENERATION, "Removed zone (" + next
							+ ") from candidates because it is adjacent to start or exit (" + c + ")");
				it.remove();
			}
		}
	}

}
