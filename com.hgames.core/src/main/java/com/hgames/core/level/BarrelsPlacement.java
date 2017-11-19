package com.hgames.core.level;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.zone.Rectangle;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
class BarrelsPlacement extends LevelPlacement {

	private static final Direction[] BUFFER = new Direction[9];
	private static final Coord[] FOUR_CORNERS = new Coord[4];

	BarrelsPlacement(Level<?> level, ILevelBuildingInstructions instructions, RNG stable, RNG detail) {
		super(level, instructions, stable, detail);
	}

	void placeBarrels(LevelGenerator lg, DungeonPrepper gmap) {
		final Map<Coord, BarrelKind> barrels = instructions.getBarrels();
		if (barrels != null) {
			placeBarrelsAsInstructed(barrels);
			return;
		}

		/* Generate barrels randomly */

		int nbSpots = lg.getNumberOfBarrelsSpots(level.depth);
		while (0 < nbSpots) {
			final int howManyBarrels = 1 + stable.nextInt(4);
			final boolean placed = placeBarrel(gmap, howManyBarrels, lg.getBarrelKind());
			if (placed)
				nbSpots--;
			else
				break;
		}

		if (0 < nbSpots)
			Global.log(Tags.GENERATION, "Could not place " + nbSpots + " barrel spot" + (nbSpots == 1 ? "" : "s"),
					false);
	}

	/** @return Whether the placement was successful. */
	private boolean placeBarrel(DungeonPrepper prepper, int howManyBarrels, BarrelKind bk) {
		assert bk != null;
		final List<Zone> rooms = prepper.getAvailableRooms(stable);
		final int nbr = rooms.size();

		for (int i = 0; i < nbr; i++) {
			final Zone z = rooms.get(i);
			final Zone room_ = z.getDelegate();
			if (!(room_ instanceof Rectangle))
				continue;
			final Rectangle room = (Rectangle) room_;
			/* Limit the number of barrels according to the room's size */
			final int hmb = Math.min(room.size() / 4, howManyBarrels);
			/* Dry trial */
			if (placeBarrelsIn(prepper, room, hmb, bk, true)) {
				/* Place */
				final boolean success = placeBarrelsIn(prepper, room, hmb, bk, false);
				assert success;
				// Book the room to avoid interferences with other features
				prepper.bookAvailableRoom(z);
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
	private boolean placeBarrelsIn(DungeonPrepper gmap, Rectangle room, int howMany, BarrelKind bk, boolean dry) {
		assert bk != null;
		Rectangle.Utils.getAll4Corners(room, FOUR_CORNERS);
		assert 4 == FOUR_CORNERS.length;
		for (int i = 0; i < 4; i++) {
			prepareDirectionsBuffer(i);
			if (placeBarrelsAround(gmap, FOUR_CORNERS[i], howMany, bk, dry)) {
				if (!dry && Global.DEBUG)
					Global.log(Tags.GENERATION, "Placed a barrel spot of size " + howMany + " in corner #" + i + " of "
							+ room.toString().toLowerCase(), false);
				return true;
			}
		}
		return true;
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
	 * @return Whether {@code howMany} barrels could be put around {@code walkable}.
	 */
	private boolean placeBarrelsAround(DungeonPrepper gmap, Coord walkable, int howMany, BarrelKind bk, boolean dry) {
		assert bk != null;
		int placeds = 0;
		int dir = 0;
		final /* @Nullable */ Collection<Coord> mandatoryPath = gmap.getMandatoryPath();
		while (placeds < howMany && dir < BUFFER.length) {
			final Direction d = BUFFER[dir];
			final Coord where = walkable.translate(d); // FIXME CH
			placeds += placeBarrel(mandatoryPath, where, bk, dry) ? 1 : 0;
			dir++;
		}
		final boolean result = placeds == howMany;
		return result;
	}

}
