package com.hgames.core.level;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemNCoord;
import com.hgames.core.monster.MoverKind;
import com.hgames.core.pool.HPool;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Zone;
import com.hgames.rhogue.zone.Zones;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
final class LevelAddService<I extends ILevelIdentifier, T> implements ILevelAddService<I, T> {

	private final Level<I, T> level;

	LevelAddService(Level<I, T> level) {
		this.level = level;
	}

	@Override
	public /* @Nullable */ Coord addAnimateCloseToOrAtRandomLocation(Game<I, T> game,
			boolean initial, IRNG stable,
			IAnimate animate, Coord where) {
		Coord put = addAnimateElementAtOrFallback(game, initial, animate, where, stable, Direction.OUTWARDS, false);
		if (put == null)
			put = addAnimateElementAtRandomLocation(game, initial, animate, stable, false);
		return put;
	}

	@Override
	public /* @Nullable */ Coord addAnimateElementAtOrFallback(
			/* @Nullable */ Game<I, T> game, boolean initial,
			IAnimate ae, Coord c, IRNG stable, /* @Nullable */ Collection<? extends Coord> alts,
			boolean checkForbiddenPlacement, boolean dry) {
		Coord put = isPlacementForbidden(c) ? null : addAnimateElementAt(game, initial, ae, c, null, dry);
		if (put == null && alts != null) {
			for (Coord alt : alts) {
				put = isPlacementForbidden(c) ? null : addAnimateElementAt(game, initial, ae, alt, null, dry);
				if (put != null)
					break;
			}
		}
		if (put == null)
			put = addAnimateElementAtRandomLocation(game, initial, ae, stable, dry);
		return put;
	}

	@Override
	public Coord addAnimateElementAtOrFallback(/* @Nullable */ Game<I, T> game,
			boolean initial, IAnimate ae, Coord c,
			IRNG stable, Direction[] alts, boolean dry) {
		Coord put = addAnimateElementAt(game, initial, ae, c, alts, dry);
		if (put == null)
			put = addAnimateElementAtRandomLocation(game, initial, ae, stable, dry);
		return put;
	}

	@Override
	public /* @Nullable */ Coord addAnimateElementAt(/* @Nullable */ Game<I, T> game,
			boolean initial, IAnimate ae,
			Coord c, /* @Nullable */ Direction[] alts, boolean dry) {
		/* Try 'c' exactly */
		if (level.addWalkerAt(initial, ae, c, dry)) {
			if (!dry && !initial) {
				assert game != null;
				notifyPlacement(game, ae);
			}
			return c;
		}

		/* Try a cell close to 'c' */
		if (alts != null) {
			for (Direction alt : alts) {
				final Coord neighbor = c.translate(alt);
				if (alt != null && level.addWalkerAt(initial, ae, neighbor, dry)) {
					if (!dry && !initial) {
						assert game != null;
						notifyPlacement(game, ae);
					}
					return neighbor;
				}
			}
		}

		return null;
	}

	@Override
	public /* @Nullable */ Coord addAnimateElementAtRandomLocation(
			/* @Nullable */ Game<I, T> game, boolean initial,
			IAnimate ae, IRNG detail, boolean dry) {
		final List<Coord> possibles = level.getWalkables(ae.getMonsterKind().toMoverKind());
		for (Coord c : detail.getRandomStartIterable(possibles)) {
			if (isPlacementForbidden(c))
				continue;
			if (addAnimateElementAt(game, initial, ae, c, Direction.OUTWARDS, dry) != null)
				return c;
		}
		return null;
	}

	@Override
	public boolean addAnimates(/*@Nullable*/ Game<I, T>  game, boolean initial, HPool pool, IRNG stable, Zone candidate, List<IAnimate> animates, boolean dry) {
		final ArrayList<Coord> zone = pool.obtainALC();
		zone.addAll(candidate.getAll(false));
		stable.shuffleInPlace(zone);
		final int zsz = zone.size();
		try {
			final int nba = animates.size();
			// XXX Could be enhanced by looping solely on zsz
			nextAnimate: for (int i = 0; i < nba; i++) {
				final IAnimate animate = animates.get(i);
				for (int j = 0; j < zsz; j++) {
					final Coord c = zone.get(j);
					if (Animates.anyIsAt(animates, c))
						/* Booked already */
						continue;
					if (addAnimateElementAt(game, initial, animate, c, null, dry) != null) {
						animate.setCoord(c); // remember position, even if 'dry' holds
						continue nextAnimate;
					}
				}
				/* Cannot place 'animate' */
				return false;
			}
		} finally {
			pool.freeALC(zone);
		}
		return true;
	}

	@Override
	public int addBarrels(/* @Nullable */ HPool pool, IRNG stable, IRNG detail, List<? extends BarrelNCoord> barrels,
			/* @Nullable */ PlacementFallbackStrategy strategy, boolean dry) {
		final int bound = barrels.size();
		if (bound == 0)
			return 0;
		int result = 0;
		final LevelPlacement<I> placement = new LevelPlacement<I>(level, null, stable, detail);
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
		final LightLevelPlacement<I> placement = new LightLevelPlacement<I>(level, null, stable, detail);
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
			boolean checkForbiddenPlacement, /* @Nullable */ PlacementFallbackStrategy strategy, boolean dry) {
		final int bound = items.size();
		if (bound == 0)
			return 0;
		int result = 0;
		final LevelPlacement<I> placement = new LevelPlacement<I>(level, null, stable, detail);
		for (int i = 0; i < bound; ++i) {
			final ItemNCoord bnc = items.get(i);
			final boolean placed = placement.placeItem(pool, bnc.item, bnc.coord, checkForbiddenPlacement, strategy,
					dry);
			result += (placed ? 1 : 0);
		}
		return result;
	}

	@Override
	public int addGroupAt(Game<I, T> game, Coord center, boolean shuffle,
			/* @Nullable */ Direction[] around,
			boolean initial, /* @Nullable */ List<IAnimate> animates, /* @Nullable */ MoverKind movek_, int nbAnimates,
			/* @Nullable */ Collection<Coord> acc, boolean dry) {
		int result = 0;
		if ((animates == null && movek_ == null) || center == null) {
			Global.errLog(Tags.GAME, "Precondition of " + getClass().getSimpleName() + "::addGroupAt is violated.");
			assert false;
			return result;
		}
		final int objective = animates == null ? nbAnimates : animates.size();
		if (objective == 0)
			return result;
		if (animates != null && objective != animates.size()) {
			assert false;
			return result;
		}
		if (shuffle && around != null)
			game.getStableRNG().shuffleInPlace(around);
		final MoverKind movek = movek_ == null ? animates.get(0).getMonsterKind().toMoverKind() : movek_;
		if (animates == null) {
			if (tryAddAnimate(movek, initial, center)) {
				result++;
				if (acc != null)
					acc.add(center);
			}
			if (around != null) {
				int didx = 0;
				while (result < objective && didx < around.length) {
					final Direction dir = around[didx];
					final Coord neighbor = center.translate(dir);
					if (tryAddAnimate(movek, initial, neighbor)) {
						result++;
						if (acc != null)
							acc.add(neighbor);
					}
					didx++;
				}
			}
		} else {
			{
				final IAnimate fst = animates.get(0);
				if (addAnimateElementAt(game, initial, fst, center, null, dry) != null) {
					result++;
					if (acc != null)
						acc.add(center);
				}
			}
			if (around != null) {
				int didx = 0;
				while (result < objective && didx < around.length) {
					final IAnimate animate = animates.get(result);
					if (animate == null) {
						assert false;
						break;
					}
					final Direction dir = around[didx];
					final Coord neighbor = center.translate(dir);
					if (addAnimateElementAt(game, initial, animate, neighbor, null, dry) != null) {
						result++;
						if (acc != null)
							acc.add(neighbor);
					}
					didx++;
				}
			}
		}
		assert result <= objective;
		return result;
	}

	@Override
	public boolean addItemCloseTo(IRNG stable, IRNG detail, Item item, Coord destination, boolean dry) {
		final LightLevelPlacement<I> placement = new LightLevelPlacement<I>(level, null, stable, detail);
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
		final boolean result = Zones.anyContains(level.forbiddenPlacement, c);
		return result;
	}

	@Override
	public boolean tryAddAnimate(MoverKind movek, boolean initial, Coord c) {
		final IMapCell mc = level.getMapCellAt(c);
		return mc != null && mc.canPutAnimate(initial, movek, false);
	}

	private void notifyPlacement(Game<I, T> game, IAnimate ae) {
		level.getEventHandler().postPlacement(game, ae, ae.toCoord(), true);
	}
}
