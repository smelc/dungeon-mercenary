package com.hgames.core.level;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.core.grid.DungeonSymbols;
import com.hgames.core.grid.Grids;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.corridor.CorridorComputer;
import com.hgames.rhogue.generation.corridor.Corridors;
import com.hgames.rhogue.generation.map.Dungeon;
import com.hgames.rhogue.generation.map.DungeonSymbol;

import squidpony.squidgrid.mapping.Rectangle;
import squidpony.squidgrid.mapping.RectangleRoomFinder;
import squidpony.squidgrid.mapping.styled.TilesetType;
import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.AStarSearch.SearchType;
import squidpony.squidmath.Coord;
import squidpony.squidmath.CoordPacker;

/**
 * @author smelC
 */
public interface MapGenerator {

	public RawMap getRawMap(int depth) throws UnbuildableLevel;

	public /* @Nullable */ TilesetType getTilesetType(int depth);

	public int getWaterPercentage(int depth);

	public int getGrassPercentage(int depth);

	public int getHighGrassPercentage(int depth);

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
	public class RawMap {

		protected final Dungeon dungeon;

		/**
		 * The path between stairs, that should not be blocked. Only consists of
		 * cardinal moves. Beware that Level<?> takes ownership of this set upon
		 * its creation.
		 */
		private final HashSet<Coord> pathBetweenStairs;

		/** {@code null} if not yet computed */
		protected /* @Nullable */ List<Rectangle> rectangleRooms;

		protected /* @Nullable */ Map<Rectangle, Integer> roomToIndex;

		protected /* @Nullable */ List<Coord[]> grasses;

		private /* @Nullable */ List<Zone> chasms;

		/** {@code null} if not yet computed */
		private transient /* @Nullable */ Corridors corridors;

		public RawMap(Dungeon dungeon, HashSet<Coord> pathBetweenStairs) {
			this.dungeon = dungeon;
			this.pathBetweenStairs = pathBetweenStairs;
		}

		/**
		 * @throws Exception
		 *             If no (player-walkable) path between stairs can be found.
		 */
		public RawMap(Dungeon dungeon, Coord stairUp, Coord stairDown) throws Exception {
			this.dungeon = dungeon;

			final double[][] aStarMap = Searchs.astarMapForStairsPath(dungeon.getMap());
			/*
			 * Find a path in-between stairs, and make sure water don't spill on
			 * that. If it does, turn it into shallow water.
			 */
			final Queue<Coord> path = new AStarSearch(aStarMap, SearchType.MANHATTAN).path(stairUp.x,
					stairUp.y, stairDown.x, stairDown.y);
			if (path == null)
				throw new Exception("Cannot find path between stairs");
			this.pathBetweenStairs = Utils.toHashSet(path);
		}

		public Dungeon getDungeon() {
			return dungeon;
		}

		/* Should never return false */
		public boolean hasMandatoryPath() {
			return pathBetweenStairs != null;
		}

		public HashSet<Coord> getMandatoryPath() {
			return pathBetweenStairs;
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

		/**
		 * @return The rectangle rooms of this map. Generated on demand and then
		 *         cached. A reference to this class' inner state is returned.
		 */
		public List<Rectangle> getRectangleRooms() {
			if (rectangleRooms == null) {
				rectangleRooms = findRooms(rawMap);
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
				Global.errLog(Tags.GENERATION, "Cannot book a Rectangle room before computing them");
				return;
			}
			final boolean rmed = rectangleRooms.remove(rectangle);
			if (!rmed)
				Global.errLog(Tags.GENERATION, "Rectangle room already booked. A bug is likely lurking");
		}

		public int getIndex(Rectangle r) {
			final Integer idx = roomToIndex.get(r);
			if (idx == null) {
				Global.errLog(Tags.GENERATION, "No such rectangle room:" + r + ". A bug is likely lurking");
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
			return chasms == null ? Collections.<Zone> emptyList() : chasms;
		}

		public List<Coord[]> getGrasses() {
			if (grasses == null) {
				/* Need to compute it */
				final ArrayList<short[]> islands = CoordPacker
						.split(CoordPacker.pack(rawMap, DungeonSymbols.getSym(DungeonSymbol.GRASS)));
				grasses = new ArrayList<>(islands.size());
				/* Translate from short[] to Coord[] */
				for (short[] island : islands)
					grasses.add(CoordPacker.allPacked(island));
			}
			assert grasses != null;
			return grasses;
		}

		public boolean contains(Zone z, char c) {
			for (Coord coord : z) {
				if (rawMap[coord.x][coord.y] != c)
					return false;
			}
			return true;
		}

		public boolean hasStairs(Coord stairUp, Coord stairDown) {
			if (rawMap[stairUp.x][stairUp.y] != DungeonSymbols.getSym(DungeonSymbol.STAIR_UP))
				return false;
			if (rawMap[stairDown.x][stairDown.y] != DungeonSymbols.getSym(DungeonSymbol.STAIR_DOWN))
				return false;
			return true;
		}

		public Corridors getCorridors() {
			if (corridors == null) {
				final CorridorComputer cc = buildCorridorComputer(rawMap);
				corridors = cc.compute();
			}
			return corridors;
		}

		public static List<Rectangle> findRooms(char[][] rawMap) {
			final RectangleRoomFinder rrf = buildRectangleRoomsFinder(rawMap);
			final List<Rectangle> rooms = rrf.findRectangles();
			Collections.sort(rooms, Rectangle.Utils.SIZE_COMPARATOR);
			final List<Rectangle> result = new ArrayList<>(rooms.size());
			final int nrr = rooms.size();
			/* Because we want the largest rooms first */
			for (int i = nrr - 1; 0 <= i; i--)
				result.add(rooms.get(i));
			return result;
		}

		public static CorridorComputer buildCorridorComputer(char[][] map) {
			final CorridorComputer cc = new CorridorComputer(map) {
				@Override
				protected boolean isCorridor(char c) {
					return RawMap.isCorridorCell(DungeonSymbols.ofSym(c));
				}

				@Override
				protected boolean isCorridorNeighbor(char c) {
					return RawMap.isCorridorNeighborCell(DungeonSymbols.ofSym(c));
				}

			};
			return cc;
		}

		public static boolean isCorridorCell(DungeonSymbol rms) {
			switch (rms) {
			case CHASM:
			case DEEP_WATER:
			case DOOR:
			case SHALLOW_WATER:
			case STAIR_DOWN:
			case STAIR_UP:
				return false;
			case WALL:
				return false;
			case FLOOR:
			case GRASS:
			case HIGH_GRASS:
				return true;
			}
			throw Utils.newUnmatchedISE(rms);
		}

		private static RectangleRoomFinder buildRectangleRoomsFinder(char[][] rawMap) {
			final RectangleRoomFinder rrf = new RectangleRoomFinder(rawMap);
			for (DungeonSymbol rms : DungeonSymbol.values()) {
				switch (rms) {
				case FLOOR:
					/*
					 * Should be useless, because it is the default symbol ('.')
					 */
					rrf.addFloorCharacter(DungeonSymbols.getSym(rms));
					continue;
				case CHASM:
				case DOOR:
				case GRASS:
				case HIGH_GRASS:
				case SHALLOW_WATER:
				case STAIR_DOWN:
				case STAIR_UP:
				case WALL:
				case DEEP_WATER:
					/* Consider as wall for placing altars */
					rrf.removeFloorCharacter(DungeonSymbols.getSym(rms));
					continue;
				}
				throw Utils.newUnmatchedISE(rms);
			}
			return rrf;
		}

		private static boolean isCorridorNeighborCell(DungeonSymbol rms) {
			switch (rms) {
			case WALL:
			case STAIR_DOWN:
			case STAIR_UP:
			case DEEP_WATER:
			case DOOR:
				return true;
			case CHASM:
			case SHALLOW_WATER:
			case FLOOR:
			case GRASS:
			case HIGH_GRASS:
				return false;
			}
			throw Utils.newUnmatchedISE(rms);
		}

		@Override
		public String toString() {
			return Grids.printc(rawMap);
		}
	}
}
