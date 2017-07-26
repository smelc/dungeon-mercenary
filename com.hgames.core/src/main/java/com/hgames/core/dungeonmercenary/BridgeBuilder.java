package com.hgames.core.dungeonmercenary;

import java.util.Collection;

import com.hgames.core.grid.DungeonSymbols;
import com.hgames.core.grid.IGridConfiguration.RawMapSymbol;
import com.hgames.core.level.MapGenerator.RawMap;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
class BridgeBuilder {

	private final RawMap gmap;
	private final boolean allowATurn;
	private /* @Nullable */ Direction lastStraightBridgeDirection;

	BridgeBuilder(RawMap gmap, boolean allowATurn) {
		this.gmap = gmap;
		this.allowATurn = allowATurn;
	}

	/**
	 * @param start
	 * @param end
	 * @param dry
	 * @param acc
	 *            Where to record affected cells. Or null.
	 * @return The bridge's size.
	 */
	int build(RNG stable, Coord start, Coord end, Collection<Coord> acc, boolean dry) {
		if (needTurn(start, end)) {
			if (!allowATurn)
				return 0;
			final boolean b = stable.nextBoolean();
			final Coord turn1 = getTurn(start, end, b);
			final Coord turn2 = getTurn(start, end, !b);
			assert DungeonUtility.inLevel(gmap.rawMap, turn1);
			assert DungeonUtility.inLevel(gmap.rawMap, turn2);
			final Coord pivot = turnBadness(turn1) < turnBadness(turn2) ? turn1 : turn2;
			int result = 0;
			result += buildLine(start, false, pivot, true, acc, dry);
			result += buildLine(pivot, false, end, false, acc, dry);
			/* Always erase */
			lastStraightBridgeDirection = null;
			return result;
		} else {
			/* Reset */
			lastStraightBridgeDirection = null;
			return buildLine(start, false, end, false, acc, dry);
		}
	}

	Direction getLastStraightBridgeDirection() {
		return lastStraightBridgeDirection;
	}

	private int buildLine(Coord start, boolean includeStart, Coord end, boolean includeEnd,
			Collection<Coord> acc, boolean dry) {
		/* is 'x' fixed ? */
		final boolean x = start.x == end.x;
		assert x || start.y == end.y;
		final int min = x ? Math.min(start.y, end.y) : Math.min(start.x, end.x);
		final int max = x ? Math.max(start.y, end.y) : Math.max(start.x, end.x);
		assert min <= max;
		int result = 0;
		for (int i = min; i <= max; i++) {
			if (i == min && !includeStart)
				continue;
			final Coord build = Coord.get(x ? start.x : i, x ? i : start.y);
			if (i == min + 1) {
				if (start.isAdjacent(build))
					lastStraightBridgeDirection = start.toGoTo(build);
				else {
					assert end.isAdjacent(build);
					lastStraightBridgeDirection = build.toGoTo(end);
				}
			}
			if (i == max && !includeEnd)
				break;
			if (!dry) {
				buildBridgeCell(build);
				if (acc != null)
					acc.add(build);
			}
			result++;
		}
		return result;
	}

	private void buildBridgeCell(Coord c) {
		gmap.rawMap[c.x][c.y] = DungeonSymbols.getSym(RawMapSymbol.FLOOR);
	}

	private boolean needTurn(Coord start, Coord end) {
		if (start.x == end.x)
			return false;
		if (start.y == end.y)
			return false;
		return true;
	}

	private /* @Nullable */ Coord getTurn(Coord start, Coord end, boolean takeLeft) {
		if (start.x == end.x)
			/* No turn needed */
			return null;
		if (start.y == end.y)
			/* No turn needed */
			return null;
		final boolean startOnLeft = start.x < end.x;
		// final boolean startLower = end.y < start.y;
		final int x = takeLeft ? (startOnLeft ? start.x : end.x) : (startOnLeft ? end.x : start.x);
		final int y = takeLeft ? (startOnLeft ? end.y : start.y) : (startOnLeft ? start.y : end.y);
		return Coord.get(x, y);
	}

	/** A turn is bad if it isn't surrounded by a lot chasm cells */
	private int turnBadness(Coord c) {
		int result = 0;
		final char chasm = DungeonSymbols.getSym(RawMapSymbol.CHASM);
		for (Direction out : Direction.OUTWARDS) {
			final Coord neighbor = c.translate(out);
			if (!DungeonUtility.inLevel(gmap.rawMap, neighbor))
				result++;
			if (gmap.rawMap[neighbor.x][neighbor.y] != chasm)
				result++;
		}
		return result;
	}

}
