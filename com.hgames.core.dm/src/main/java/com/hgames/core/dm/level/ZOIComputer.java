package com.hgames.core.dm.level;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.grid.IGridConfiguration.RawMapSymbol;
import com.hgames.core.dm.level.MapGenerator.RawMap;
import com.hgames.rhogue.zone.EmptyZone;
import com.hgames.rhogue.zone.Zones;

import squidpony.SquidTags;
import squidpony.squidai.ZOI;
import squidpony.squidgrid.Radius;
import squidpony.squidgrid.mapping.Rectangle;
import squidpony.squidgrid.zone.ListZone;
import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.Coord;
import squidpony.squidmath.CoordPacker;

/**
 * A ZOI that uses center of rooms.
 * 
 * @author smelC
 */
class ZOIComputer {

	protected final Level<?> level;

	/** {@code null} when deserializing */
	protected final /* @Nullable */ RawMap gmap;

	protected /* @Nullable */ Map<Coord, short[]> centerToRedCarpetZOI;
	protected /* @Nullable */ Map<Coord, short[]> centerToSpecialRoomZOI;

	ZOIComputer(Level<?> level, /* @Nullable */ RawMap gmap) {
		this.level = level;
		this.gmap = gmap;
	}

	Coord[] getRedCarpetZOI(Coord roomCenter) {
		computeCenterToZOI(true);

		final short[] s = centerToRedCarpetZOI.get(roomCenter);
		if (s == null) {
			Global.infoLog(SquidTags.GENERATION, "Asking the ZOI of an unknown center: " + roomCenter);
			return new Coord[0];
		}

		return CoordPacker.allPacked(s);
	}

	@Deprecated
	Zone getSpecialRoomsZOI(Coord roomCenter) {
		computeCenterToZOI(false);

		final short[] s = centerToSpecialRoomZOI.get(roomCenter);
		if (s == null) {
			Global.infoLog(SquidTags.GENERATION, "Asking the ZOI of an unknown center: " + roomCenter);
			return EmptyZone.INSTANCE;
		}

		final Coord[] allPacked = CoordPacker.allPacked(s);
		final List<Coord> list = new ArrayList<Coord>(allPacked.length);
		for (Coord c : allPacked)
			list.add(c);
		return new ListZone(list);
	}

	List<Coord> getCenters() {
		final List<Rectangle> rooms;
		if (gmap == null)
			rooms = RawMap.findRooms(level.rawMap);
		else
			rooms = gmap.getRectangleRooms();
		final List<Coord> result = new ArrayList<>(rooms.size());
		for (Rectangle r : rooms)
			result.add(Rectangle.Utils.center(r));
		return result;
	}

	/** @return A freshly brewed list. */
	List<Zone> getSpecialRooms() {
		computeCenterToZOI(false);
		final List<Zone> result = new ArrayList<Zone>(centerToSpecialRoomZOI.size());
		for (short[] value : centerToSpecialRoomZOI.values())
			result.add(Zones.newListZone(CoordPacker.allPacked(value)));
		return result;
	}

	private void computeCenterToZOI(boolean redCarpet) {
		if (redCarpet && centerToRedCarpetZOI != null)
			return;
		if (!redCarpet && centerToSpecialRoomZOI != null)
			return;
		/* Need to compute it */
		final List<Coord> centers_ = getCenters();
		final Coord[] centers = new Coord[centers_.size()];
		centers_.toArray(centers);

		final Set<Coord> doors, grasses;
		{
			doors = level.turnFoosIntoBlahsOrBackInRawMap(RawMapSymbol.DOOR, null, RawMapSymbol.WALL);
			if (redCarpet)
				grasses = level.turnFoosIntoBlahsOrBackInRawMap(RawMapSymbol.GRASS, null, RawMapSymbol.WALL);
			else
				grasses = Collections.emptySet();
		}

		final ZOI zoi = new ZOI(centers, level.rawMap, Radius.CIRCLE);

		{
			level.turnFoosIntoBlahsOrBackInRawMap(RawMapSymbol.DOOR, doors, RawMapSymbol.WALL);
			if (redCarpet)
				level.turnFoosIntoBlahsOrBackInRawMap(RawMapSymbol.GRASS, grasses, RawMapSymbol.WALL);
		}

		final short[][] zois = zoi.calculate();
		final Map<Coord, short[]> map = new HashMap<>(zois.length);
		if (redCarpet)
			centerToRedCarpetZOI = map;
		else
			centerToSpecialRoomZOI = map;
		for (int i = 0; i < zois.length; i++)
			map.put(centers[i], zois[i]);
	}
}
