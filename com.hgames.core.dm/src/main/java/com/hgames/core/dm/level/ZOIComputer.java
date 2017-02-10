package com.hgames.core.dm.level;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.grid.IGridConfiguration.RawMapSymbol;
import com.hgames.core.dm.level.MapGenerator.RawMap;

import squidpony.SquidTags;
import squidpony.squidai.ZOI;
import squidpony.squidgrid.Radius;
import squidpony.squidgrid.mapping.Rectangle;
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

	protected /* @Nullable */ Map<Coord, short[]> centerToZOI;

	ZOIComputer(Level<?> level, /* @Nullable */ RawMap gmap) {
		this.level = level;
		this.gmap = gmap;
	}

	Coord[] getZOI(Coord roomCenter) {
		if (centerToZOI == null) {
			/* Need to compute it */
			final List<Coord> centers_ = getCenters();
			final Coord[] centers = new Coord[centers_.size()];
			centers_.toArray(centers);

			final Set<Coord> doors = level.turnFoosIntoBlahsOrBackInRawMap(RawMapSymbol.DOOR, null,
					RawMapSymbol.WALL);
			final Set<Coord> grasses = level.turnFoosIntoBlahsOrBackInRawMap(RawMapSymbol.GRASS, null,
					RawMapSymbol.WALL);
			final ZOI zoi = new ZOI(centers, level.rawMap, Radius.CIRCLE);
			level.turnFoosIntoBlahsOrBackInRawMap(RawMapSymbol.DOOR, doors, RawMapSymbol.WALL);
			level.turnFoosIntoBlahsOrBackInRawMap(RawMapSymbol.GRASS, grasses, RawMapSymbol.WALL);

			final short[][] zois = zoi.calculate();
			centerToZOI = new HashMap<>(zois.length);
			for (int i = 0; i < zois.length; i++)
				centerToZOI.put(centers[i], zois[i]);
		}

		final short[] s = centerToZOI.get(roomCenter);
		if (s == null) {
			Global.infoLog(SquidTags.GENERATION, "Asking the ZOI of an unknown center: " + roomCenter);
			return new Coord[0];
		}

		return CoordPacker.allPacked(s);
	}

	protected List<Coord> getCenters() {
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
}
