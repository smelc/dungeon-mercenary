package com.hgames.core.level;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.hgames.rhogue.generation.map.Dungeon;
import com.hgames.rhogue.generation.map.DungeonGenerator;
import com.hgames.rhogue.generation.map.rgenerator.DelegatingRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.IRoomGenerator;
import com.hgames.rhogue.zone.Zone;
import com.hgames.rhogue.zone.Zones;

import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * Zones that are available, i.e. that have not yet been used for a special
 * capacity (altar, treasure room, quest, vampire cross, etc.).
 * 
 * @author smelC
 */
public class AvailableZones implements Serializable {

	@Deprecated
	private final List<Zone> rooms;
	private final List<Zone> watermarkedRooms;
	private final List<Zone> watermarklessRooms;
	private final List<Zone> corridors;

	private transient DungeonGenerator gen;

	private static final long serialVersionUID = 2807380354487551380L;

	/** An empty instance, for dungeon that aren't generated randomly */
	public AvailableZones() {
		this.rooms = Collections.<Zone>emptyList();
		this.watermarkedRooms = Collections.<Zone>emptyList();
		this.watermarklessRooms = Collections.<Zone>emptyList();
		this.corridors = Collections.<Zone>emptyList();
		this.gen = null;
	}

	/**
	 * An instance using info coming from {@code gen} and {@code dungeon}.
	 * 
	 * @param gen
	 * @param dungeon
	 */
	public AvailableZones(DungeonGenerator gen, Dungeon dungeon) {
		final List<Zone> drooms = dungeon.getRooms();
		final int drsz = drooms.size();
		this.rooms = new ArrayList<Zone>(drsz);
		this.watermarkedRooms = new ArrayList<Zone>();
		this.watermarklessRooms = new ArrayList<Zone>(drsz);

		final Coord start = dungeon.getStair(true);
		final Coord exit = dungeon.getStair(false);

		for (int i = 0; i < drsz; i++) {
			final Zone room = drooms.get(i);
			if (Zones.isAdjacentTo(room, start) || Zones.isAdjacentTo(room, exit))
				/* This one isn't available from the start */
				continue;

			this.rooms.add(room);
			final boolean hasWatermark;
			final IRoomGenerator rg = gen.getRoomGenerator(room);
			if (rg == null) {
				assert false;
				hasWatermark = false;
			} else {
				hasWatermark = rg instanceof DelegatingRoomGenerator;
			}
			(hasWatermark ? watermarkedRooms : watermarklessRooms).add(room);
		}

		this.corridors = new ArrayList<Zone>(dungeon.getCorridors());
		this.gen = gen;
	}

	/**
	 * @param room
	 *            The room to book, NOT its delegate.
	 */
	public boolean book(Zone z) {
		boolean rmed = this.watermarklessRooms.remove(z);
		if (rmed)
			assert !this.watermarkedRooms.contains(z);
		else
			rmed |= this.watermarkedRooms.remove(z);
		if (!rmed)
			rmed |= this.corridors.remove(z);
		assert rmed;
		if (!rmed) {
			final Zone delegate = z.getDelegate();
			if (delegate != z)
				/* Try to recover */
				rmed |= book(z.getDelegate());
		}
		return rmed;
	}

	public boolean contains(Zone z) {
		return watermarkedRooms.contains(z) || watermarklessRooms.contains(z) || corridors.contains(z);
	}

	public void freeDungeonGenerator() {
		this.gen = null;
	}

	/**
	 * @param stable
	 *            How to shuffle the result
	 * @param watermark
	 *            The watermark that rooms should have, or anything negative if
	 *            none.
	 * @return
	 */
	public List<Zone> getAvailableRooms(RNG stable, int watermark) {
		final List<Zone> result = 0 <= watermark ? watermarkedRooms : watermarklessRooms;
		if (stable != null)
			stable.shuffleInPlace(result);
		return result;
	}

	public List<Zone> getAvailableCorridors(RNG stable) {
		if (stable != null)
			stable.shuffleInPlace(corridors);
		return corridors;
	}

	public boolean hasWatermark(Zone room, int watermark) {
		if (gen == null)
			return false;
		final IRoomGenerator rg = gen.getRoomGenerator(room);
		if (rg == null) {
			assert false;
			return false;
		}
		if (!(rg instanceof DelegatingRoomGenerator))
			return false;
		return ((DelegatingRoomGenerator) rg).getIdentifier() == watermark;
	}

	public boolean isEmpty() {
		return watermarkedRooms.isEmpty() && watermarklessRooms.isEmpty() && corridors.isEmpty();
	}
}
