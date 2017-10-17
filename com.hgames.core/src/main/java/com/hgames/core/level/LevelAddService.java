package com.hgames.core.level;

import java.util.Collection;
import java.util.List;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.ItemNCoord;
import com.hgames.core.pool.HPool;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
class LevelAddService implements ILevelAddService {

	private final Level<?> level;

	LevelAddService(Level<?> level) {
		this.level = level;
	}

	@Override
	public boolean addAnimateElementAtOrFallback(boolean initial, IAnimate ae, Coord c, RNG detail,
			/* @Nullable */ Collection<? extends Coord> alts, boolean dry) {
		boolean put = addAnimateElementAt(initial, ae, c, null, dry);
		if (!put && alts != null) {
			for (Coord alt : alts) {
				put |= addAnimateElementAt(initial, ae, alt, null, dry);
				if (put)
					break;
			}
		}
		if (!put)
			put |= addAnimateElementAtRandomLocation(initial, ae, detail, dry);
		return put;
	}

	@Override
	public boolean addAnimateElementAtOrFallback(boolean initial, IAnimate ae, Coord c, RNG detail, Direction[] alts,
			boolean dry) {
		boolean put = addAnimateElementAt(initial, ae, c, alts, dry);
		if (!put)
			put |= addAnimateElementAtRandomLocation(initial, ae, detail, dry);
		return put;
	}

	@Override
	public boolean addAnimateElementAt(boolean initial, IAnimate ae, Coord c, /* @Nullable */ Direction[] alts,
			boolean dry) {
		/* Try 'c' exactly */
		if (level.addWalkerAt(initial, ae, c, dry)) {
			requestColorUpdateLights(ae);
			return true;
		}

		/* Try a cell close to 'c' */
		if (alts != null) {
			for (Direction alt : alts) {
				if (alt != null && level.addWalkerAt(initial, ae, c.translate(alt), dry)) {
					requestColorUpdateLights(ae);
					return true;
				}
			}
		}

		return false;
	}

	@Override
	public boolean addAnimateElementAtRandomLocation(boolean initial, IAnimate ae, RNG detail, boolean dry) {
		final boolean waterborn = ae.getMonsterKind().isWaterborn();
		for (Coord c : detail.getRandomStartIterable(waterborn ? level.deepWaters : level.floors)) {
			if (addAnimateElementAt(initial, ae, c, Direction.OUTWARDS, dry))
				return true;
		}
		return false;
	}

	@Override
	public int addBarrels(/* @Nullable */ HPool pool, RNG stable, RNG detail, List<? extends BarrelNCoord> barrels,
			/* @Nullable */ PlacementFallbackStrategy strategy, boolean dry) {
		final int bound = barrels.size();
		if (bound == 0)
			return 0;
		int result = 0;
		final LevelPlacement placement = new LevelPlacement(level, null, stable, detail);
		for (int i = 0; i < bound; ++i) {
			final BarrelNCoord bnc = barrels.get(i);
			final boolean placed = placement.placeBarrel(pool, level.mandatoryPath, bnc.bk, bnc.c, strategy, dry);
			result += (placed ? 1 : 0);
		}
		return result;
	}

	@Override
	public int addItems(/* @Nullable */ HPool pool, RNG stable, RNG detail, List<? extends ItemNCoord> items,
			/* @Nullable */ PlacementFallbackStrategy strategy, boolean dry) {
		final int bound = items.size();
		if (bound == 0)
			return 0;
		int result = 0;
		final LevelPlacement placement = new LevelPlacement(level, null, stable, detail);
		for (int i = 0; i < bound; ++i) {
			final ItemNCoord bnc = items.get(i);
			final boolean placed = placement.placeItem(pool, bnc.item, bnc.coord, strategy, dry);
			result += (placed ? 1 : 0);
		}
		return result;
	}

	private void requestColorUpdateLights(IAnimate ae) {
		if (ae != null && ae.getLightColor() != null)
			level.extras.colorLightingUpToDate &= false;
	}
}
