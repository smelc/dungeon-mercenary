package com.hgames.core.level.placement;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.level.AvailableZones;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.DungeonPrepper;
import com.hgames.core.level.ILevelBuildingInstructions;
import com.hgames.core.level.Level;
import com.hgames.core.level.LevelGenerator;
import com.hgames.core.level.LightLevelPlacement;
import com.hgames.core.level.PlacementFallbackStrategy;
import com.hgames.core.level.PlacementFallbackStrategy.FallbackStrategyKind;
import com.hgames.core.pool.HPool;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.dungeon.Dungeon;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Rectangle;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
// TODO CH Could be made a subtype of SkeletalPlacement instead.
public final class BarrelPlacement<I extends ILevelIdentifier> extends LightLevelPlacement<I> {

	private static final Direction[] BUFFER = new Direction[Direction.values().length];
	private static final Direction[] OUTWARDS_BUFFER = new Direction[Direction.OUTWARDS.length];
	private static final Coord[] FOUR_CORNERS = new Coord[4];
	private static final List<Direction> GOOD_DIRS = new ArrayList<Direction>();

	public BarrelPlacement(Level<I, ?> level, ILevelBuildingInstructions instructions, IRNG stable, IRNG detail) {
		super(level, instructions, stable, detail);
	}

	/** Method called when building a level */
	public void placeBarrels(LevelGenerator<I, ?> lg, DungeonPrepper gmap) {
		if (instructions == null) {
			assert false;
			return;
		}

		final Map<Coord, BarrelKind> barrels = instructions.getBarrels();
		if (barrels != null) {
			placeBarrelsAsInstructed(barrels);
			return;
		}

		/* Generate barrels randomly */

		int nbSpots = lg.getNumberOfBarrelsSpots(stable, level.getIdentifier());
		while (0 < nbSpots) {
			final int howManyBarrels = 1 + stable.nextInt(4);
			final boolean placed = placeBarrelsSpot(gmap, howManyBarrels, lg.getNextBarrelKind(stable));
			if (placed)
				nbSpots--;
			else
				break;
		}

		if (0 < nbSpots)
			Global.log(Tags.GENERATION, "Could not place " + nbSpots + " barrel spot" + (nbSpots == 1 ? "" : "s"),
					false);
	}

	/** Method called whenever */
	public boolean placeBarrel(/* @Nullable */ HPool pool, /* @Nullable */ Collection<Coord> mandatoryPath,
			BarrelKind bk, Coord c, /* @Nullable */ PlacementFallbackStrategy strategy, boolean dry) {
		boolean placed = placeBarrel(mandatoryPath, c, bk, dry);
		if (placed || strategy == null)
			return placed;
		final FallbackStrategyKind fsk = strategy.getFSKind();
		switch (fsk) {
		case CARDINALS:
		case OUTWARDS:
			final Direction[] alts = fsk == FallbackStrategyKind.CARDINALS ? Direction.CARDINALS : Direction.OUTWARDS;
			for (int i = 0; i < alts.length && !placed; i++)
				placed |= placeBarrel(mandatoryPath, c.translate(alts[i]), bk, dry);
			return placed;
		case RADIUS:
			final ArrayList<Coord> circle = (ArrayList<Coord>) DungeonUtility.circle(c.x, c.y, 3,
					pool == null ? null : pool.obtainALC());
			final int bound = circle.size();
			for (int i = 0; i < bound && !placed; i++)
				placed |= placeBarrel(mandatoryPath, circle.get(i), bk, dry);
			if (pool != null)
				pool.freeALC(circle);
			return placed;
		}
		throw Utils.newUnmatchedISE(fsk);
	}

	/** @return Whether the placement was successful. */
	private boolean placeBarrelsSpot(DungeonPrepper prepper, int howManyBarrels, BarrelKind bk) {
		assert bk != null;
		final AvailableZones availables = prepper.getAvailables();
		final List<Zone> rooms = availables.getAvailableRooms(stable, -1);
		final int nbr = rooms.size();

		for (int i = 0; i < nbr; i++) {
			final Zone z = rooms.get(i);
			final Zone room_ = z.getDelegate();
			/* Limit the number of barrels according to the room's size */
			final int hmb = Math.min(room_.size() / 4, howManyBarrels);
			/* Dry trial */
			final boolean corner = stable.nextBoolean();
			boolean success = false;
			if (corner && room_ instanceof Rectangle)
				success |= placeBarrelsInCorner(prepper, (Rectangle) room_, hmb, bk, false);
			if (!success)
				/*
				 * Do not give the delegate zone, as the initial zone is more efficient
				 * (CachingZone).
				 */
				success |= placeBarrelsInTheMiddle(prepper, z, hmb, bk, false);
			if (success) {
				availables.book(z);
				return true;
			}
		}

		return false;
	}

	private void placeBarrelsAsInstructed(Map<Coord, BarrelKind> barrels) {
		if (barrels == null || barrels.isEmpty())
			/* Nothing to do */
			return;

		for (Map.Entry<Coord, BarrelKind> entry : barrels.entrySet()) {
			final Coord c = entry.getKey();
			final BarrelKind bk = entry.getValue();
			if (c == null || bk == null)
				/* Should not happen */
				continue;
			final IMapCell mc = level.grid.map[c.x][c.y];
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				Global.errLog(Tags.CUSTOM_MAP, "Cannot place barrel on " + mc.getMapCellKind());
				continue;
			case FLOOR:
				placeBarrelAt((IMapCell.Floor) mc, c, bk, false);
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
	}

	/**
	 * @param gmap
	 * @param room
	 *            Where to place the barrels
	 * @param howMany
	 *            How many barrels to place
	 * @param bk
	 * @param dry
	 *            Whether this is a dry run.
	 * @param corners_
	 *            A shared buffer of size 4.
	 * @return {@code true} if the barrel spot could be placed
	 */
	private boolean placeBarrelsInCorner(DungeonPrepper gmap, Rectangle room, int howMany, BarrelKind bk, boolean dry) {
		assert bk != null;
		Rectangle.Utils.getAll4Corners(room, FOUR_CORNERS);
		assert 4 == FOUR_CORNERS.length;
		for (int i = 0; i < 4; i++) {
			prepareDirectionsBuffer(i);
			if (placeBarrelsAround(gmap, room, FOUR_CORNERS[i], howMany, bk, dry)) {
				if (!dry && Global.DEBUG)
					Global.log(Tags.GENERATION, "Placed a barrel spot of size " + howMany + " in corner #" + i + " of "
							+ room.toString().toLowerCase(), false);
				return true;
			}
		}
		return false;
	}

	/**
	 * @param gmap
	 * @param room
	 * @param internalBorder
	 *            room's internal border
	 * @param howMany
	 *            How many barrels to place
	 * @param bk
	 * @param dry
	 *            Whether this is a dry run.
	 * @param corners_
	 *            A shared buffer of size 4.
	 * @return {@code true} if the barrel spot could be placed
	 */
	private boolean placeBarrelsInTheMiddle(DungeonPrepper gmap, Zone room, int howMany, BarrelKind bk, boolean dry) {
		final Collection<Coord> mandatoryPath = gmap.getMandatoryPath();
		final Collection<Coord> internalBorder = room.getInternalBorder();
		final Coord rcenter = room.getCenter();
		final Direction shift = stable.getRandomElement(Direction.OUTWARDS);
		final int distance = stable.between(0, 3);
		final Coord bcenter = rcenter.translate(shift, distance);
		assert Direction.OUTWARDS.length == OUTWARDS_BUFFER.length;
		stable.shuffle(Direction.OUTWARDS, OUTWARDS_BUFFER);
		int placeds = 0;
		/* Dry trial */
		GOOD_DIRS.clear();
		for (int i = 0; i < howMany && placeds < howMany; i++) {
			final Direction dir = getDirectionForPlacementInMiddle(i);
			final Coord coord = bcenter.translate(dir);
			if (internalBorder.contains(coord) || !room.contains(coord))
				continue;
			assert room.contains(coord);
			if (placeBarrel(mandatoryPath, coord, bk, true)) {
				GOOD_DIRS.add(dir);
				placeds++;
			}
		}
		if (placeds < howMany)
			/* Cannot place enough barrels */
			return false;
		final int gdsz = GOOD_DIRS.size();
		assert gdsz == howMany;
		/* It's doable, let's do it */
		placeds = 0;
		for (int i = 0; i < gdsz; i++) {
			final Direction dir = GOOD_DIRS.get(i);
			final Coord coord = bcenter.translate(dir);
			assert !internalBorder.contains(coord) && room.contains(coord);
			final boolean done = placeBarrel(mandatoryPath, coord, bk, false);
			assert done;
			placeds++;
		}
		assert howMany == placeds;
		if (Global.DEBUG)
			Global.infoLog(Tags.GENERATION,
					"Placed a " + bk + " barrel spot of size " + placeds + " in middle of room");
		return howMany <= placeds;
	}

	private /* @Nullable */ Direction getDirectionForPlacementInMiddle(int barrelIdx) {
		if (OUTWARDS_BUFFER.length <= barrelIdx)
			return null;
		if (barrelIdx == 0)
			/* Start by the center */
			return Direction.NONE;
		else
			return OUTWARDS_BUFFER[barrelIdx];
	}

	private void prepareDirectionsBuffer(int i) {
		assert 0 <= i && i < 4;
		/* Must be consistent with code in Rectangle.Util.getAll4Corners */
		assert BUFFER.length == 9;
		BUFFER[0] = Direction.NONE;
		// i == 0 <=> DOWN_LEFT corner;
		// i == 1 <=> DOWN_RIGHT corner;
		// i == 2 <=> UP_RIGHT corner;
		// i == 3 <=> UP_LEFT corner;
		switch (i) {
		case 0:
			BUFFER[1] = Direction.RIGHT;
			break;
		case 1:
			BUFFER[1] = Direction.UP;
			break;
		case 2:
			BUFFER[1] = Direction.LEFT;
			break;
		case 3:
			BUFFER[1] = Direction.DOWN;
			break;
		default:
			Global.errLog(Tags.GENERATION, "Unrecognized corner index: " + i);
			/* Do something nevertheless */
			prepareDirectionsBuffer(0);
		}

		for (int j = 2; j < BUFFER.length; j++)
			BUFFER[j] = BUFFER[j - 1].counterClockwise();
	}

	/**
	 * @param room
	 *            The room where the barrels are being placed.
	 * @return Whether {@code howMany} barrels could be put around {@code walkable}.
	 */
	private boolean placeBarrelsAround(DungeonPrepper gmap, Zone room, Coord coord, int howMany, BarrelKind bk,
			boolean dry) {
		assert bk != null;
		assert room.contains(coord);
		int placeds = 0;
		int dir = 0;
		final /* @Nullable */ Collection<Coord> mandatoryPath = gmap.getMandatoryPath();
		final Dungeon dungeon = gmap.getDungeon();
		while (placeds < howMany && dir < BUFFER.length) {
			final Direction d = BUFFER[dir];
			final Coord where = coord.translate(d);
			if (adjacentToAnotherRoom(dungeon, room, where, Direction.CARDINALS))
				/*
				 * Cell is cardinally adjacent to another room, i.e. it's on a doorway. It's
				 * inadequate for a barrel.
				 */
				return false;
			/* place individual barrel, forbidding it to fall */
			placeds += placeBarrel(mandatoryPath, where, bk, dry) ? 1 : 0;
			dir++;
		}
		final boolean result = placeds == howMany;
		return result;
	}

	/**
	 * @param room
	 * @param coord
	 * @return true if {@code coord} is adjacent (via {@code dirs}= to a room that
	 *         is NOT {@code room}.
	 */
	private boolean adjacentToAnotherRoom(Dungeon dungeon, Zone room, Coord coord, Direction[] dirs) {
		final Zone delegate = room.getDelegate();
		for (Direction dir : dirs) {
			final Coord close = coord.translate(dir);
			if (level.getMapCellAt(close) == null)
				/* Out of bound, it's fine */
				continue;
			final Zone zclose = dungeon.findRoomOrCorridorContaining(close);
			/*
			 * If 'zclose' is null, it's fine; it means 'close' is not in a room/corridor.
			 * It can be a wall, deep water, etc.
			 */
			if (zclose != null && zclose.getDelegate() != delegate)
				return true;
		}
		return false;
	}
}
