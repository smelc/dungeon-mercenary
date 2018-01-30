package com.hgames.core.level;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import com.hgames.core.Global;
import com.hgames.core.IRace;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.Dungeon;
import com.hgames.rhogue.generation.map.DungeonGenerator;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.AStarSearch.SearchType;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * A wrapper around {@link Dungeon}, mostly for historical reasons; before I was
 * using my own dungeon generator.
 * 
 * @author smelC
 */
public class DungeonPrepper implements Serializable {

	/**
	 * The {@link DungeonGenerator} used to generate {@link #dungeon} or null if the
	 * dungeon wasn't randomly generated, or null if after {@link Level}'s
	 * constructor.
	 */
	protected /* @Nullable */ DungeonGenerator dgen;
	protected final Dungeon dungeon;
	protected Map<IAnimate, Zone> placement;

	/**
	 * The path between stairs, that should not be blocked. Only consists of
	 * cardinal moves. Beware that Level<?> takes ownership of this set upon its
	 * creation.
	 */
	private final HashSet<Coord> pathBetweenStairs;

	/** {@code null} if not yet computed */
	protected /* @Nullable */ List<Zone> availableRooms;

	private static final long serialVersionUID = 2525254932069601265L;

	public DungeonPrepper(/* @Nullable */ DungeonGenerator dgen, Dungeon dungeon, HashSet<Coord> pathBetweenStairs) {
		this.dgen = dgen;
		this.dungeon = dungeon;
		this.pathBetweenStairs = pathBetweenStairs;
	}

	/**
	 * @throws Exception
	 *             If no (player-walkable) path between stairs can be found.
	 */
	public DungeonPrepper(/* @Nullable */ DungeonGenerator dgen, Dungeon dungeon) throws Exception {
		this.dgen = dgen;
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

	public void addPlacementInstruction(Map<IAnimate, Zone> map) {
		if (this.placement != null)
			Global.errLog(Tags.GENERATION, "Instructions for placing monsters are specified twice");
		this.placement = map;
	}

	/**
	 * @param room
	 *            The room to book, NOT its delegate.
	 */
	public void bookAvailableRoom(Zone room) {
		if (availableRooms == null) {
			Global.errLog(Tags.GENERATION, "Cannot book a room before computing them");
			return;
		}
		boolean rmed = availableRooms.remove(room);
		if (!rmed) {
			Global.errLog(Tags.GENERATION, "Room (" + room + ") could not be booked. A bug is likely lurking.");
			rmed = availableRooms.remove(room.getDelegate());
			if (rmed)
				Global.errLog(Tags.GENERATION, "But its delegate room could be booked.");
			else
				Global.errLog(Tags.GENERATION, "And its delegate room could not be booked either.");
		}
	}

	/**
	 * @param stable
	 * @param minSize
	 *            The minimum size, or something negative not to check the minimum
	 *            size.
	 * @param minWidth
	 *            The minimum width, or something negative not to check the minimum
	 *            width.
	 * @param minHeight
	 *            The minimum height , or something negative not to check the
	 *            minimum height.
	 * @param filterBySafetyDistance
	 *            Whether rooms close to the starting stair should be filtered out.
	 * @return A room in {@link #getAvailableRooms(RNG)}, whose size is in [min,
	 *         max]; or null.
	 */
	public Zone findAvailableRoomBySize(RNG stable, int minSize, int minWidth, int minHeight,
			boolean filterBySafetyDistance) {
		final List<Zone> candidates = getAvailableRooms(stable);
		final int nbr = candidates.size();
		for (int i = 0; i < nbr; i++) {
			final Zone candidate = candidates.get(i);
			if (0 <= minSize && candidate.size() <= minSize)
				continue;
			if (0 <= minWidth && candidate.getWidth() <= minWidth)
				continue;
			if (0 <= minHeight && candidate.getHeight() <= minHeight)
				continue;
			if (filterBySafetyDistance && isCloseToStart(candidate))
				continue;
			return candidate;
		}
		return null;
	}

	public void freeDungeonGenerator() {
		this.dgen = null;
	}

	/**
	 * @param stable
	 *            Give something non null to shuffle the result.
	 * @return The rooms of this map. Generated on demand and then cached. A
	 *         reference to this class' inner state is returned.
	 * 
	 *         <p>
	 *         Consider checking {@link #isCloseToStart(Zone)} on members of the
	 *         result;
	 *         </p>
	 */
	public List<Zone> getAvailableRooms(RNG stable) {
		if (availableRooms == null)
			availableRooms = new ArrayList<Zone>(dungeon.getRooms());
		assert availableRooms != null;
		if (stable != null)
			stable.shuffleInPlace(availableRooms);
		return availableRooms;
	}

	public List<Zone> getCorridors() {
		return dungeon.getCorridors();
	}

	public Dungeon getDungeon() {
		return dungeon;
	}

	public /* @Nullable */ DungeonGenerator getDungeonGenerator() {
		return dgen;
	}

	public List<Zone> getChasms() {
		return dungeon.getChasms();
	}

	public HashSet<Coord> getMandatoryPath() {
		return pathBetweenStairs;
	}

	/**
	 * @param animate
	 * @return The zone where to put {@code animate} (returned by
	 *         {@link #getMonsters()}) or null if can be placed freely.
	 */
	public /* @Nullable */ Zone getPlacingZone(IAnimate animate) {
		return placement == null ? null : placement.get(animate);
	}

	public boolean hasChasm() {
		return !getChasms().isEmpty();
	}

	/* Should never return false */
	public boolean hasMandatoryPath() {
		return pathBetweenStairs != null;
	}

	/**
	 * @param animate
	 * @return Whether {@link #getPlacingZone(IAnimate)} is non null.
	 */
	public boolean hasPlacingZone(IAnimate animate) {
		return getPlacingZone(animate) != null;
	}

	/**
	 * @param zone
	 * @return {@code true} if this zone shouldn't received dangerous stuff, because
	 *         it's too close to the incoming stair.
	 */
	public boolean isCloseToStart(Zone zone) {
		final double sightDistance = getSafetySightDistance();
		final Coord center = zone.getCenter();
		final double safetyDistance = sightDistance + ((zone.getHeight() + zone.getWidth()) / 2);
		final boolean result = dungeon.getStair(true).distance(center) <= safetyDistance;
		return result;
	}

	@Override
	public String toString() {
		return dungeon.dirtyPrint();
	}

	public static double getSafetySightDistance() {
		/*
		 * The longest sight distance, to be safe for all players (sight rings being
		 * ignored)
		 */
		return IRace.ELF.getSightDistance();
	}
}