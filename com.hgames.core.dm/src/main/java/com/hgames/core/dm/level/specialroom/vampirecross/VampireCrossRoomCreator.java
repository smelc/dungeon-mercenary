package com.hgames.core.dm.level.specialroom.vampirecross;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.dm.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.dm.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.dm.level.specialroom.SpecialRoomKind;
import com.hgames.core.dm.pool.HPool;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.zone.ListZone;
import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class VampireCrossRoomCreator extends AbstractSpecialRoomCreator {

	/**
	 * See http://i.imgur.com/MitOdo2.png for examples of circles. Size 2
	 * circle:
	 * 
	 * <pre>
	 * ...o...
	 * ..ooo..
	 * .ooooo.
	 * ..ooo..
	 * ...o...
	 * </pre>
	 * 
	 * Size 3 circle:
	 * 
	 * <pre>
	 * ....3....
	 * ..33333..
	 * ..33333..
	 * .3333333.
	 * ..33333..
	 * ..33333..
	 * ....3....
	 * </pre>
	 */

	@Override
	public int minRoomSize() {
		return 5 * 7; // see picture above
	}

	@Override
	public int maxRoomSize() {
		// see picture above
		return 7 * 9;
	}

	@Override
	public SpecialRoomKind getSpecialRoomKind() {
		return SpecialRoomKind.VAMPIRE_CIRCLE;
	}

	@Override
	protected int getOccurencesBound() {
		return 1;
	}

	@Override
	protected boolean redCarpetifyZone() {
		return false;
	}

	@Override
	protected /* @Nullable */ SpecialRoomCreatorResult create(SpecialRoomCreatorInput input, Zone candidate) {
		final HPool pool = input.getPool();
		final Level<?> level = input.getLevel();
		final Zone perimeter = getPerimeterOf(pool, level, input.getPathBetweenStairs(), candidate);
		if (perimeter == null)
			return null;
		final SpecialRoomCreatorResult result = new SpecialRoomCreatorResult(candidate, false, null);
		result.addRedCarpetZone(perimeter);
		return result;
	}

	private /* @Nullable */ Zone getPerimeterOf(HPool pool, Level<?> level,
			Collection<Coord> pathBetweenStairs, Zone candidate) {
		final Coord center = candidate.getCenter();
		final List<Coord> result = getCrossAt(center);
		final int rsz = result.size();
		nextc: for (int i = 0; i < rsz; i++) {
			final Coord c = result.get(i);
			if (!candidate.contains(c))
				// The cross goes out of the candidate Zone.
				return null;
			if (pathBetweenStairs.contains(c))
				return null;
			for (Direction dir : Direction.CARDINALS) {
				final Coord d = c.translate(dir);
				final IMapCell neighbor = level.getMapCellAt(d);
				if (neighbor != null) {
					switch (neighbor.getMapCellKind()) {
					case CHASM:
					case WALL:
						continue;
					case FLOOR:
						continue nextc;
					}
					throw Utils.newUnmatchedMapCellKind(neighbor);
				}
			}
			/*
			 * There's a cell in the cross that has no cardinal neighbor floor.
			 */
			return null;
		}
		return new ListZone(result);
	}

	// http://i.imgur.com/TthDxrx.png
	@SuppressWarnings("unused")
	private static List<Coord> getDiamondAt(Coord c) {
		final List<Coord> result = new ArrayList<Coord>(8);
		for (Direction dir : Direction.DIAGONALS)
			result.add(c.translate(dir));
		result.add(Coord.get(c.x + 2, c.y));
		result.add(Coord.get(c.x - 2, c.y));
		result.add(Coord.get(c.x, c.y + 2));
		result.add(Coord.get(c.x, c.y - 2));
		return result;
	}

	// http://i.imgur.com/J2aLUJ0.png
	private static List<Coord> getCrossAt(Coord c) {
		final List<Coord> result = new ArrayList<Coord>(8);
		result.add(c);
		final Coord up = c.translate(Direction.UP);
		result.add(up);
		result.add(up.translate(Direction.UP));
		result.add(c.translate(Direction.UP_LEFT));
		result.add(c.translate(Direction.UP_RIGHT));
		final Coord down = c.translate(Direction.DOWN);
		result.add(down);
		result.add(down.translate(Direction.DOWN));
		return result;
	}

}
