package com.hgames.shared.level;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.hgames.shared.Game.UnbuildableLevel;
import com.hgames.shared.Global;
import com.hgames.shared.Utils;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.grid.IGridConfiguration.RawMapSymbol;

import squidpony.SquidTags;
import squidpony.squidgrid.mapping.Rectangle;
import squidpony.squidgrid.mapping.RectangleRoomFinder;
import squidpony.squidgrid.mapping.styled.TilesetType;
import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.Coord;
import squidpony.squidmath.CoordPacker;

/**
 * @author smelC
 */
public interface MapGenerator {

	public GeneratedMap getRawMap(IGridConfiguration config, int depth) throws UnbuildableLevel;

	public /* @Nullable */ TilesetType getTilesetType(int depth);

	public int getWaterPercentage(int depth);

	public int getGrassPercentage(int depth);

	public int getDoorsPercentage(int depth);

	/**
	 * @param depth
	 * @return An array as long as the number of chasms requested, with the
	 *         percentage of the map they should fill.
	 */
	public int[] getChasms(int depth);

	/**
	 * @author smelC
	 */
	public class GeneratedMap {

		public final char[][] rawMap;

		/** The path between stairs, that should not be blocked */
		public final Set<Coord> pathBetweenStairs;

		/** {@code null} if not yet computed */
		protected /* @Nullable */ List<Rectangle> rectangleRooms;

		protected /* @Nullable */ Map<Rectangle, Integer> roomToIndex;

		protected /* @Nullable */ List<Coord[]> grasses;

		private /* @Nullable */ List<Zone> chasms;

		public GeneratedMap(char[][] rawMap, Set<Coord> pathBetweenStairs) {
			this.rawMap = rawMap;
			this.pathBetweenStairs = pathBetweenStairs;
		}

		/**
		 * @param chasm
		 *            Coordinates of a chasm pool in {@link #rawMap}.
		 */
		public void addChasm(Zone chasm) {
			if (chasm == null || chasm.isEmpty())
				return;
			if (chasms == null)
				chasms = new ArrayList<Zone>();
			chasms.add(chasm);
		}

		public static List<Rectangle> findRooms(char[][] rawMap, IGridConfiguration config) {
			final RectangleRoomFinder rrf = buildRectangleRoomsFinder(rawMap, config);
			final List<Rectangle> rooms = rrf.findRectangles();
			Collections.sort(rooms, Rectangle.Utils.SIZE_COMPARATOR);
			final List<Rectangle> result = new ArrayList<>(rooms.size());
			final int nrr = rooms.size();
			/* Because we want the largest rooms first */
			for (int i = nrr - 1; 0 <= i; i--)
				result.add(rooms.get(i));
			return result;
		}

		/**
		 * @param config
		 * @return The rectangle rooms of this map. Generated on demand and then
		 *         cached. A reference to this class' inner state is returned.
		 */
		public List<Rectangle> getRectangleRooms(IGridConfiguration config) {
			if (rectangleRooms == null) {
				rectangleRooms = findRooms(rawMap, config);
				final int nbr = rectangleRooms.size();
				roomToIndex = new HashMap<Rectangle, Integer>(nbr);
				for (int i = 0; i < nbr; i++)
					roomToIndex.put(rectangleRooms.get(i), i);
			} /* end if(rectangleRooms == null) */
			assert rectangleRooms != null;
			assert roomToIndex != null;
			return rectangleRooms;
		}

		public void removeRectangleRoom(Rectangle rectangle) {
			if (rectangleRooms == null) {
				Global.errLog(SquidTags.GENERATION, "Cannot book a Rectangle room before computing them");
				return;
			}
			final boolean rmed = rectangleRooms.remove(rectangle);
			if (!rmed)
				Global.errLog(SquidTags.GENERATION, "Rectangle room already booked. A bug is likely lurking");
		}

		public int getIndex(Rectangle r) {
			final Integer idx = roomToIndex.get(r);
			if (idx == null) {
				Global.errLog(SquidTags.GENERATION,
						"No such rectangle room:" + r + ". A bug is likely lurking");
				return -1;
			} else
				return idx;
		}

		public boolean hasChasm() {
			if (chasms == null)
				return false;
			final int nbc = chasms.size();
			for (int i = 0; i < nbc; i++) {
				if (!chasms.get(i).isEmpty())
					return true;
			}
			return false;
		}

		public List<Zone> getChasms() {
			return chasms;
		}

		public List<Coord[]> getGrasses(IGridConfiguration config) {
			if (grasses == null) {
				/* Need to compute it */
				final ArrayList<short[]> islands = CoordPacker
						.split(CoordPacker.pack(rawMap, config.terpretni(RawMapSymbol.GRASS)));
				grasses = new ArrayList<>(islands.size());
				/* Translate from short[] to Coord[] */
				for (short[] island : islands)
					grasses.add(CoordPacker.allPacked(island));
			}
			assert grasses != null;
			return grasses;
		}

		private static RectangleRoomFinder buildRectangleRoomsFinder(char[][] rawMap,
				IGridConfiguration config) {
			final RectangleRoomFinder rrf = new RectangleRoomFinder(rawMap);
			for (RawMapSymbol rms : RawMapSymbol.values()) {
				switch (rms) {
				case EMPTY:
					/*
					 * Should be useless, because it is the default symbol ('.')
					 */
					rrf.addFloorCharacter(config.terpretni(rms));
					continue;
				case CHASM:
				case DOOR:
				case GRASS:
				case SHALLOW_WATER:
				case STAIR_DOWN:
				case STAIR_UP:
				case WALL:
				case WATER:
					/* Consider as wall for placing altars */
					rrf.removeFloorCharacter(config.terpretni(rms));
					continue;
				}
				throw Utils.newUnmatchedISE(rms);
			}
			return rrf;
		}
	}
}
