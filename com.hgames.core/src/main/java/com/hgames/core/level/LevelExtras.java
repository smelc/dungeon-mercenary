package com.hgames.core.level;

import java.io.Serializable;
import java.util.ArrayList;

import com.hgames.core.Utils;
import com.hgames.core.game.Game;
import com.hgames.core.grid.Grids;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor;
import com.hgames.core.gridelement.IMapCell.MapCellKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemNCoord;
import com.hgames.core.pool.HPool;
import com.hgames.core.team.Team;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public class LevelExtras<T> implements Serializable {

	protected final Level<T> level;

	public boolean seenWhiteGhost = false;
	/**
	 * Whether color lighting is up-to-date. In this polarity, so that it's false
	 * upon creating and deserialization. Updated when a light source moves, is
	 * added, or is killed.
	 */
	public transient boolean colorLightingUpToDate = false;

	private static final long serialVersionUID = 5955601992175305193L;

	LevelExtras(Level<T> level) {
		this.level = level;
	}

	/**
	 * @return The number of members of {@code team} around {@code center}, in a
	 *         radius of {@code radius}.
	 */
	public boolean hasWalkableMemberOfIn(/* @Nullable */ HPool pool, Team team, Coord center, boolean includeCenter,
			int radius) {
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
			final ArrayList<Coord> circle = (ArrayList<Coord>) DungeonUtility.circle(center.x, center.y, radius,
					pool == null ? null : pool.obtainALC());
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

	/**
	 * Please don't go crazy on calling this method. It isn't good practice.
	 */
	public /* @Nullable */ MapCellKind getMapCellKindAt(int x, int y) {
		if (!DungeonUtility.inLevel(level.grid.map, x, y))
			return null;
		else
			return level.grid.map[x][y].getMapCellKind();
	}

	public boolean hasWalkerOfTeamAt(Team team, int x, int y) {
		final IAnimate w = getWalkerAt(x, y);
		return w != null && w.getTeam().equals(team);
	}

	/**
	 * @return Whether {@code animate} got added
	 */
	// FIXME CH Move me to ILevelAddService
	public boolean addAnimateCloseToOrAtRandomLocation(Game<?> game, boolean initial, RNG detail, IAnimate animate,
			Coord where) {
		boolean added = level.getAddService().addAnimateElementAtOrFallback(game, initial, animate, where, detail,
				Direction.OUTWARDS, false);
		if (!added)
			added |= level.getAddService().addAnimateElementAtRandomLocation(game, initial, animate, detail, false);
		return added;
	}

	// FIXME CH Move me to ILevelAddService
	public boolean addBarrelCloseTo(RNG stable, RNG detail, BarrelKind bk, Coord where, boolean dry) {
		final LightLevelPlacement placement = new LightLevelPlacement(level, stable, detail);
		boolean placed = placement.placeBarrel(null, where, bk, dry);
		if (placed)
			return true;
		for (Direction d : Direction.OUTWARDS) {
			placed |= placement.placeBarrel(null, where.translate(d), bk, dry);
			if (placed)
				break;
		}
		return placed;
	}

	// FIXME CH Move me to ILevelAddService
	public boolean addItemCloseTo(RNG stable, RNG detail, Item item, Coord destination, boolean dry) {
		final LightLevelPlacement placement = new LightLevelPlacement(level, stable, detail);
		boolean placed = placement.placeItem(destination, item, dry);
		if (placed)
			return true;
		for (Direction d : Direction.OUTWARDS) {
			placed |= placement.placeItem(destination.translate(d), item, dry);
			if (placed)
				break;
		}
		return placed;
	}

	/**
	 * @param game
	 * @param c
	 * @param rmed
	 * @param kill
	 *            true if {@code rmed} is an {@link IAnimate} that is removed
	 *            because it is being killed. {@code false} otherwise.
	 * @return Whether the removal was done.
	 */
	public boolean removeMovable(Game<?> game, Coord c, Movable rmed, boolean kill) {
		switch (rmed.getMovableKind()) {
		case ANIMATE:
			final IAnimate animate = (IAnimate) rmed;
			level.remove(game, animate, kill, c, false);
			return true;
		case BARREL:
		case ITEM:
			return removeNonAnimateMovable(c, rmed);
		}
		throw Utils.newUnmatchedISE(rmed.getMovableKind());
	}

	private boolean removeNonAnimateMovable(Coord c, Movable rmed) {
		if (!level.grid.isInGrid(c))
			return false;
		final IMapCell mc = level.grid.getCellAt(c);
		switch (mc.getMapCellKind()) {
		case CHASM:
			switch (rmed.getMovableKind()) {
			case ANIMATE:
				assert false;
				return false;
			case BARREL:
			case ITEM:
				/* Barrel or item cannot be on a chasm */
				return false;
			}
			throw Utils.newUnmatchedISE(rmed.getMovableKind());
		case FLOOR:
			final Floor floor = (Floor) mc;
			switch (rmed.getMovableKind()) {
			case ANIMATE:
				assert false;
				return false;
			case BARREL:
				final BarrelKind bk = ((BarrelNCoord) rmed).bk;
				if (floor.getBarrelKind() == bk) {
					floor.removeBarrel();
					return true;
				} else
					return false;
			case ITEM:
				final Item item = ((ItemNCoord) rmed).item;
				if (floor.getOnFloor() == item) {
					floor.remove(false, true, false);
					return true;
				} else
					return false;
			}
			throw Utils.newUnmatchedISE(rmed.getMovableKind());
		case WALL:
			return false;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}
}
