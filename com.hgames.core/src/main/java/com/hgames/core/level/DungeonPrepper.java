package com.hgames.core.level;

import java.io.Serializable;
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
import com.hgames.rhogue.generation.map.rgenerator.DelegatingRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.IRoomGenerator;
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

	protected final AvailableZones availables;

	private static final long serialVersionUID = 2525254932069601265L;

	public DungeonPrepper(/* @Nullable */ DungeonGenerator dgen, Dungeon dungeon, AvailableZones availables,
			HashSet<Coord> pathBetweenStairs) {
		this.dgen = dgen;
		this.dungeon = dungeon;
		this.availables = availables;
		this.pathBetweenStairs = pathBetweenStairs;
	}

	/**
	 * @throws Exception
	 *             If no (player-walkable) path between stairs can be found.
	 */
	public DungeonPrepper(/* @Nullable */ DungeonGenerator dgen, Dungeon dungeon, AvailableZones availables)
			throws Exception {
		this.dgen = dgen;
		this.dungeon = dungeon;
		this.availables = availables;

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

	public AvailableZones getAvailables() {
		return availables;
	}

	/**
	 * @param watermark
	 *            The watermark that the room should have, or anything negative if
	 *            watermark shouldn't be used.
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
	public Zone findAvailableRoomBySize(int watermark, RNG stable, int minSize, int minWidth, int minHeight,
			boolean filterBySafetyDistance) {
		final List<Zone> candidates = availables.getAvailableRooms(stable, watermark);
		final int nbr = candidates.size();
		for (int i = 0; i < nbr; i++) {
			final Zone candidate = candidates.get(i);
			if (!compatibleWatermark(watermark, candidate))
				continue;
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

	public void afterLevelConstruction() {
		availables.freeDungeonGenerator();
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

	private boolean compatibleWatermark(int watermark, Zone zone) {
		final IRoomGenerator rg = dgen == null ? null : dgen.getRoomGenerator(zone);
		if (0 <= watermark) {
			if (rg == null)
				return false;
			if (rg instanceof DelegatingRoomGenerator)
				return ((DelegatingRoomGenerator) rg).getIdentifier() == watermark;
			else
				return false;
		} else {
			if (rg == null)
				return true;
			if (rg instanceof DelegatingRoomGenerator)
				return ((DelegatingRoomGenerator) rg).getIdentifier() < 0;
			else
				return true;
		}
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