package com.hgames.core.level;

import java.util.Collection;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemNCoord;
import com.hgames.core.monster.MoverKind;
import com.hgames.core.pool.HPool;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Zones;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
final class LevelAddService<T> implements ILevelAddService<T> {

	private final Level<T> level;

	LevelAddService(Level<T> level) {
		this.level = level;
	}

	@Override
	public <I extends ILevelIdentifier> /* @Nullable */ Coord addAnimateCloseToOrAtRandomLocation(Game<I, T> game,
			boolean initial, IRNG stable,
			IAnimate animate, Coord where) {
		Coord put = addAnimateElementAtOrFallback(game, initial, animate, where, stable, Direction.OUTWARDS, false);
		if (put == null)
			put = addAnimateElementAtRandomLocation(game, initial, animate, stable, false);
		return put;
	}

	@Override
	public <I extends ILevelIdentifier> /* @Nullable */ Coord addAnimateElementAtOrFallback(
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
	public <I extends ILevelIdentifier> Coord addAnimateElementAtOrFallback(/* @Nullable */ Game<I, T> game,
			boolean initial, IAnimate ae, Coord c,
			IRNG stable, Direction[] alts, boolean dry) {
		Coord put = addAnimateElementAt(game, initial, ae, c, alts, dry);
		if (put == null)
			put = addAnimateElementAtRandomLocation(game, initial, ae, stable, dry);
		return put;
	}

	@Override
	public <I extends ILevelIdentifier> /* @Nullable */ Coord addAnimateElementAt(/* @Nullable */ Game<I, T> game,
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
	public <I extends ILevelIdentifier> /* @Nullable */ Coord addAnimateElementAtRandomLocation(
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
			boolean checkForbiddenPlacement, /* @Nullable */ PlacementFallbackStrategy strategy, boolean dry) {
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
	public <I extends ILevelIdentifier> int addGroupAt(Game<I, T> game, Coord center, boolean shuffle,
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
		final boolean result = Zones.anyContains(level.forbiddenPlacement, c);
		return result;
	}

	@Override
	public boolean tryAddAnimate(MoverKind movek, boolean initial, Coord c) {
		final IMapCell mc = level.getMapCellAt(c);
		return mc != null && mc.canPutAnimate(initial, movek, false);
	}

	private <I extends ILevelIdentifier> void notifyPlacement(Game<I, T> game, IAnimate ae) {
		level.getEventHandler().postPlacement(game, ae, ae.toCoord(), true);
	}
}
