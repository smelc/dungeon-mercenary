package com.hgames.core.level;

import java.util.Collection;
import java.util.List;

import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemNCoord;
import com.hgames.core.pool.HPool;
import com.hgames.rhogue.zone.Zones;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
class LevelAddService<T> implements ILevelAddService<T> {

	private final Level<T> level;

	LevelAddService(Level<T> level) {
		this.level = level;
	}

	@Override
	public boolean addAnimateCloseToOrAtRandomLocation(Game<T> game, boolean initial, IRNG stable, IAnimate animate,
			Coord where) {
		boolean added = addAnimateElementAtOrFallback(game, initial, animate, where, stable, Direction.OUTWARDS, false);
		if (!added)
			added |= addAnimateElementAtRandomLocation(game, initial, animate, stable, false);
		return added;
	}

	@Override
	public boolean addAnimateElementAtOrFallback(/* @Nullable */ Game<T> game, boolean initial, IAnimate ae, Coord c,
			IRNG stable,
			/* @Nullable */ Collection<? extends Coord> alts, boolean dry) {
		boolean put = addAnimateElementAt(game, initial, ae, c, null, dry);
		if (!put && alts != null) {
			for (Coord alt : alts) {
				put |= addAnimateElementAt(game, initial, ae, alt, null, dry);
				if (put)
					break;
			}
		}
		if (!put)
			put |= addAnimateElementAtRandomLocation(game, initial, ae, stable, dry);
		return put;
	}

	@Override
	public boolean addAnimateElementAtOrFallback(/* @Nullable */ Game<T> game, boolean initial, IAnimate ae, Coord c,
			IRNG stable,
			Direction[] alts, boolean dry) {
		boolean put = addAnimateElementAt(game, initial, ae, c, alts, dry);
		if (!put)
			put |= addAnimateElementAtRandomLocation(game, initial, ae, stable, dry);
		return put;
	}

	@Override
	public boolean addAnimateElementAt(/* @Nullable */ Game<T> game, boolean initial, IAnimate ae, Coord c,
			/* @Nullable */ Direction[] alts, boolean dry) {
		/* Try 'c' exactly */
		if (level.addWalkerAt(initial, ae, c, dry)) {
			if (!dry && !initial) {
				assert game != null;
				notifyPlacement(game, ae);
			}
			return true;
		}

		/* Try a cell close to 'c' */
		if (alts != null) {
			for (Direction alt : alts) {
				if (alt != null && level.addWalkerAt(initial, ae, c.translate(alt), dry)) {
					if (!dry && !initial) {
						assert game != null;
						notifyPlacement(game, ae);
					}
					return true;
				}
			}
		}

		return false;
	}

	@Override
	public boolean addAnimateElementAtRandomLocation(/* @Nullable */ Game<T> game, boolean initial, IAnimate ae,
			IRNG detail,
			boolean dry) {
		final boolean waterborn = ae.getMonsterKind().isWaterborn();
		for (Coord c : detail.getRandomStartIterable(waterborn ? level.deepWaters : level.floors)) {
			if (isPlacementForbidden(c))
				continue;
			if (addAnimateElementAt(game, initial, ae, c, Direction.OUTWARDS, dry))
				return true;
		}
		return false;
	}

	@Override
	public int addBarrels(/* @Nullable */ HPool pool, IRNG stable, IRNG detail, List<? extends BarrelNCoord> barrels,
			/* @Nullable */ PlacementFallbackStrategy strategy, boolean dry) {
		final int bound = barrels.size();
		if (bound == 0)
			return 0;
		int result = 0;
		final LevelPlacement placement = new LevelPlacement(level, null, stable, detail);
		for (int i = 0; i < bound; ++i) {
			final BarrelNCoord bnc = barrels.get(i);
			final boolean placed = placement.getBarrels().placeBarrel(pool, level.mandatoryPath, bnc.bk, bnc.c,
					strategy, dry);
			result += (placed ? 1 : 0);
		}
		return result;
	}

	@Override
	public boolean addBarrelCloseTo(IRNG stable, IRNG detail, BarrelKind bk, Coord where, boolean dry) {
		final LightLevelPlacement placement = new LightLevelPlacement(level, null, stable, detail);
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

	@Override
	public int addItems(/* @Nullable */ HPool pool, IRNG stable, IRNG detail, List<? extends ItemNCoord> items,
			boolean checkForbiddenPlacement,
			/* @Nullable */ PlacementFallbackStrategy strategy, boolean dry) {
		final int bound = items.size();
		if (bound == 0)
			return 0;
		int result = 0;
		final LevelPlacement placement = new LevelPlacement(level, null, stable, detail);
		for (int i = 0; i < bound; ++i) {
			final ItemNCoord bnc = items.get(i);
			final boolean placed = placement.placeItem(pool, bnc.item, bnc.coord, checkForbiddenPlacement, strategy,
					dry);
			result += (placed ? 1 : 0);
		}
		return result;
	}

	@Override
	public boolean addItemCloseTo(IRNG stable, IRNG detail, Item item, Coord destination, boolean dry) {
		final LightLevelPlacement placement = new LightLevelPlacement(level, null, stable, detail);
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

	@Override
	public boolean isPlacementForbidden(Coord c) {
		return Zones.contains(level.forbiddenPlacement, c);
	}

	private void notifyPlacement(Game<T> game, IAnimate ae) {
		level.getEventHandler().postPlacement(game, ae, ae.toCoord(), true);
	}
}
