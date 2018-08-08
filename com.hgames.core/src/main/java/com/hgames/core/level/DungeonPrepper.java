package com.hgames.core.level;

import java.io.Serializable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import com.hgames.core.Global;
import com.hgames.core.IRace;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.lib.GwtIncompatible;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.dungeon.Dungeon;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator;
import com.hgames.rhogue.generation.map.rgenerator.DelegatingRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.IRoomGenerator;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.AStarSearch.SearchType;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * A wrapper around {@link Dungeon}, mostly for historical reasons; before I was
 * using my own dungeon generator.
 * 
 * @author smelC
 */
public class DungeonPrepper implements Serializable {

	/**
	 * Maps with a watermark i.e. generated via a {@link DelegatingRoomGenerator} or
	 * null if none.
	 */
	protected final /* @Nullable */ Map<Zone, Integer> zoneToWatermark;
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

	public DungeonPrepper(DungeonGenerator dgen, Dungeon dungeon, AvailableZones availables,
			HashSet<Coord> pathBetweenStairs) {
		final List<Zone> rooms = dungeon.getRooms();
		final int nbr = rooms.size();
		Map<Zone, Integer> ztw = null;
		for (int i = 0; i < nbr; i++) {
			final Zone room = rooms.get(i);
			final IRoomGenerator rg = dgen.getRoomGenerator(room);
			if (rg == null) {
				assert false;
				Global.errLog(Tags.GENERATION, "Room " + room
						+ " has no associated generator. Cannot register its watermark (if any). It's not that bad.");
				continue;
			}
			if (!(rg instanceof DelegatingRoomGenerator))
				/* No watermark */
				continue;
			final DelegatingRoomGenerator drg = (DelegatingRoomGenerator) rg;
			final int watermark = drg.getIdentifier();
			if (watermark < 0) {
				assert false;
				continue;
			}
			if (ztw == null)
				ztw = new HashMap<Zone, Integer>();
			assert !ztw.containsKey(room);
			ztw.put(room, Integer.valueOf(watermark));
		}
		this.zoneToWatermark = ztw;
		this.dungeon = dungeon;
		this.availables = availables;
		this.pathBetweenStairs = pathBetweenStairs;
	}

	/**
	 * Instance built for builtin maps (text maps).
	 * 
	 * @throws Exception
	 *             If no (player-walkable) path between stairs can be found.
	 */
	public DungeonPrepper(Dungeon dungeon, AvailableZones availables) throws Exception {
		this.zoneToWatermark = null;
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

	/**
	 * @param watermark
	 *            Anything negative for no waterkmark, or a watermark.
	 * @param zone
	 * @return If {@code zone} has {@code watermark}
	 */
	public boolean compatibleWatermark(int watermark, Zone zone) {
		final int stored = getWatermark(zone);
		return watermark < 0 ? stored < 0 : watermark == stored;
	}

	public AvailableZones getAvailables() {
		return availables;
	}

	public int getWatermark(Zone room) {
		final Integer wk = zoneToWatermark == null ? null : zoneToWatermark.get(room);
		return wk == null ? -1 : wk.intValue();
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
	 * @return A room in {@link #getAvailableRooms(IRNG)}, whose size is in [min,
	 *         max]; or null.
	 */
	public Zone findAvailableRoomBySize(int watermark, IRNG stable, int minSize, int minWidth, int minHeight,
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

	public List<Zone> getCorridors() {
		return dungeon.getCorridors();
	}

	public Dungeon getDungeon() {
		return dungeon;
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
	@GwtIncompatible // System.getProperty
	public String toString() {
		return dungeon.dirtyPrint(System.getProperty("line.separator"));
	}

	public static double getSafetySightDistance() {
		/*
		 * The longest sight distance, to be safe for all players (sight rings being
		 * ignored)
		 */
		return IRace.ELF.getSightDistance();
	}
}