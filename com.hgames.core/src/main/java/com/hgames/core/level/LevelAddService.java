package com.hgames.core.level;

import java.util.BitSet;
import java.util.Collection;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.ItemNCoord;
import com.hgames.core.pool.HPool;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
class LevelAddService<T> implements ILevelAddService<T> {

	private final Level<T> level;

	LevelAddService(Level<T> level) {
		this.level = level;
	}

	@Override
	public boolean addAnimateElementAtOrFallback(Game<T> game, boolean initial, IAnimate ae, Coord c, RNG detail,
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
			put |= addAnimateElementAtRandomLocation(game, initial, ae, detail, dry);
		return put;
	}

	@Override
	public boolean addAnimateElementAtOrFallback(Game<T> game, boolean initial, IAnimate ae, Coord c, RNG detail,
			Direction[] alts, boolean dry) {
		boolean put = addAnimateElementAt(game, initial, ae, c, alts, dry);
		if (!put)
			put |= addAnimateElementAtRandomLocation(game, initial, ae, detail, dry);
		return put;
	}

	@Override
	public boolean addAnimateElementAt(Game<T> game, boolean initial, IAnimate ae, Coord c,
			/* @Nullable */ Direction[] alts, boolean dry) {
		/* Try 'c' exactly */
		if (level.addWalkerAt(initial, ae, c, dry)) {
			if (!dry && !initial)
				notifyPlacement(game, ae);
			return true;
		}

		/* Try a cell close to 'c' */
		if (alts != null) {
			for (Direction alt : alts) {
				if (alt != null && level.addWalkerAt(initial, ae, c.translate(alt), dry)) {
					if (!dry && !initial)
						notifyPlacement(game, ae);
					return true;
				}
			}
		}

		return false;
	}

	@Override
	public boolean addAnimateElementAtRandomLocation(Game<T> game, boolean initial, IAnimate ae, RNG detail,
			boolean dry) {
		final boolean waterborn = ae.getMonsterKind().isWaterborn();
		for (Coord c : detail.getRandomStartIterable(waterborn ? level.deepWaters : level.floors)) {
			if (addAnimateElementAt(game, initial, ae, c, Direction.OUTWARDS, dry))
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
			final boolean placed = placement.getBarrels().placeBarrel(pool, level.mandatoryPath, bnc.bk, bnc.c,
					strategy, dry);
			result += (placed ? 1 : 0);
		}
		return result;
	}

	@Override
	public boolean addBarrelCloseTo(RNG stable, RNG detail, BarrelKind bk, Coord where, boolean dry) {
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

	private void notifyPlacement(Game<T> game, IAnimate ae) {
		final List<IEventHandler<T>> stepEffects = level.stepEffects;
		if (stepEffects == null)
			return;

		final int nbse = stepEffects.size();

		{
			BitSet toRemove = null;
			for (int i = 0; i < nbse; i++) {
				final IEventHandler<T> stepEffect = stepEffects.get(i);
				/* Can do a lot of stuff */
				stepEffect.postPlacement(game, ae, ae.toCoord(), true);
				if (stepEffect.shouldBeRemoved()) {
					if (toRemove == null)
						toRemove = new BitSet();
					toRemove.set(i);
					if (Global.DEBUG)
						Global.infoLog(Tags.GAME,
								"Scheduling an instance of " + stepEffect.getClass().getSimpleName() + " for removal");
				}
			}
			if (toRemove != null)
				Lists.removeByIndexes(stepEffects, toRemove);
		}
	}
}
