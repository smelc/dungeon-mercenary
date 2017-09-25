package com.hgames.core.level;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.lib.Predicate;
import com.hgames.lib.iterator.Iterators;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.Dungeon;

import squidpony.squidgrid.mapping.Rectangle;
import squidpony.squidgrid.mapping.styled.TilesetType;
import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.AStarSearch.SearchType;
import squidpony.squidmath.Coord;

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
	// FIXME CH Rename me (DungeonContainer ?)
	public class RawMap implements Serializable {

		protected final Dungeon dungeon;

		/**
		 * The path between stairs, that should not be blocked. Only consists of
		 * cardinal moves. Beware that Level<?> takes ownership of this set upon its
		 * creation.
		 */
		private final HashSet<Coord> pathBetweenStairs;

		/** {@code null} if not yet computed */
		protected /* @Nullable */ List<Zone> availableRooms;
		protected /* @Nullable */ Map<Zone, Integer> roomToIndex;

		private static final long serialVersionUID = 2525254932069601265L;

		public RawMap(Dungeon dungeon, HashSet<Coord> pathBetweenStairs) {
			this.dungeon = dungeon;
			this.pathBetweenStairs = pathBetweenStairs;
		}

		/**
		 * @throws Exception
		 *             If no (player-walkable) path between stairs can be found.
		 */
		public RawMap(Dungeon dungeon) throws Exception {
			this.dungeon = dungeon;

			final double[][] aStarMap = Searchs.astarMapForStairsPath(dungeon.getMap());
			/*
			 * Find a path in-between stairs, and make sure water don't spill on that. If it
			 * does, turn it into shallow water.
			 */
			final Coord stairUp = dungeon.getStair(true);
			if (stairUp == null)
				throw new Exception("Stair up is missing");
			final Coord stairDown = dungeon.getStair(false);
			if (stairDown == null)
				throw new Exception("Stair down is missing");
			final Queue<Coord> path = new AStarSearch(aStarMap, SearchType.MANHATTAN).path(stairUp.x, stairUp.y,
					stairDown.x, stairDown.y);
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
		 * @return The rooms of this map. Generated on demand and then cached. A
		 *         reference to this class' inner state is returned.
		 */
		// FIXME CH Rename me to getAvailableRooms
		public List<Zone> getAvailableRooms() {
			if (availableRooms == null) {
				availableRooms = new ArrayList<Zone>(dungeon.getRooms());
				final int nbr = availableRooms.size();
				roomToIndex = new HashMap<Zone, Integer>(nbr);
				for (int i = 0; i < nbr; i++)
					roomToIndex.put(availableRooms.get(i), i);
			}
			assert availableRooms != null;
			assert roomToIndex != null;
			return availableRooms;
		}

		private static final Predicate<Zone> IS_RECTANGLE = new Predicate<Zone>() {
			@Override
			public boolean apply(Zone t) {
				return t instanceof Rectangle;
			}
		};

		/**
		 * @return The subset of {@link #getAvailableRooms()} that are rectangles. It is
		 *         safe to cast the returned values.
		 */
		public Iterator<Zone> getAvailableRectangles() {
			return Iterators.filter(getAvailableRooms().iterator(), IS_RECTANGLE);
		}

		public void bookRoom(Zone room) {
			if (availableRooms == null) {
				Global.errLog(Tags.GENERATION, "Cannot book a room before computing them");
				return;
			}
			final boolean rmed = availableRooms.remove(room);
			if (!rmed)
				Global.errLog(Tags.GENERATION, "Room (" + room + ") already booked. A bug is likely lurking.");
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
			// FIXME CH Implement me
			return false;
		}

		public List<Zone> getChasms() {
			// FIXME CH Implement me
			return Collections.<Zone>emptyList();
		}

		public List<Zone> getCorridors() {
			return dungeon.getCorridors();
		}

		@Override
		public String toString() {
			return dungeon.dirtyPrint();
		}
	}
}
