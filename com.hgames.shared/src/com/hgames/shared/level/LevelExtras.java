package com.hgames.shared.level;

import java.io.Serializable;
import java.util.ArrayList;

import com.hgames.shared.Utils;
import com.hgames.shared.grid.Grids;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.pool.HPool;
import com.hgames.shared.team.Team;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class LevelExtras<T> implements Serializable {

	protected final Level<T> level;

	public boolean seenWhiteGhost = false;

	private static final long serialVersionUID = 5955601992175305193L;

	LevelExtras(Level<T> level) {
		this.level = level;
	}

	/**
	 * @return The number of members of {@code team} around {@code center}, in a
	 *         radius of {@code radius}.
	 */
	public boolean hasWalkableMemberOfIn(/* @Nullable */ HPool pool, Team team, Coord center,
			boolean includeCenter, int radius) {
		final int width = level.grid.map.length;
		final int height = width == 0 ? 0 : level.grid.map[0].length;

		if (includeCenter && Grids.isInGrid(center.x, center.y, width, height)
				&& hasWalkerOfTeamAt(team, center.x, center.y))
			return true;

		if (radius <= 0)
			return false;

		if (radius == 1) {
			for (Direction dir : Direction.OUTWARDS) {
				final int dx = center.x + dir.deltaX;
				final int dy = center.y + dir.deltaY;
				if (Grids.isInGrid(dx, dy, width, height) && hasWalkerOfTeamAt(team, dx, dy))
					return true;
			}

			return false;
		} else {
			assert 1 < radius;
			final ArrayList<Coord> circle = (ArrayList<Coord>) DungeonUtility.circle(center.x, center.y,
					radius, pool == null ? null : pool.obtainALC());
			try {
				final int bound = circle.size();
				for (int i = 0; i < bound; i++) {
					final Coord c = circle.get(i);
					if (Grids.isInGrid(c, width, height) && hasWalkerOfTeamAt(team, c.x, c.y))
						return true;
				}
				return false;
			} finally {
				if (pool != null)
					pool.freeALC(circle);
			}
		}
	}

	public /* @Nullable */ IAnimate getWalkerAt(Coord c) {
		return getWalkerAt(c.x, c.y);
	}

	public /* @Nullable */ IAnimate getWalkerAt(int x, int y) {
		if (!DungeonUtility.inLevel(level.grid.map, x, y))
			return null;

		final IMapCell mc = level.grid.map[x][y];
		switch (mc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			return ((IMapCell.ChasmOrFloor) mc).getWalker();
		case WALL:
			return null;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	public boolean hasWalkerOfTeamAt(Team team, int x, int y) {
		final IAnimate w = getWalkerAt(x, y);
		return w != null && w.getTeam().equals(team);
	}

}
