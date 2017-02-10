package com.hgames.core.dm.attack;

import java.util.Iterator;

import com.hgames.core.dm.Game;
import com.hgames.core.dm.Global;
import com.hgames.core.dm.ItemOrTrap;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.level.BarrelKind;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.level.LightLevelPlacement;
import com.hgames.core.dm.messages.IMessages;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
// XXX Maybe Movable could be used instead of T, or T extends Movable
// to benefit of methods in LevelExtras.
abstract class ThingTeleporter<T> {

	protected final Game<?> game;
	protected final Level<?> level;
	protected final IAttackSolver<?> toPourInto;
	protected final LightLevelPlacement placement;

	protected ThingTeleporter(Game<?> game, Level<?> level, IAttackSolver<?> toPourInto) {
		this.game = game;
		this.level = level;
		this.toPourInto = toPourInto;
		this.placement = new LightLevelPlacement(game, level);
	}

	/**
	 * @param c
	 * @return Where the thing from {@code c} got teleported, or null.
	 */
	final /* @Nullable */ Coord teleport(Coord c) {
		if (!level.grid.isInGrid(c))
			return null;
		final IMapCell from = level.grid.getCellAt(c);
		final T t = extractFromTeleportationSource(from);
		if (t == null)
			return null;
		final Iterator<Coord> candidates = getCandidateDestinations().iterator();
		int frustration = 0;
		while (frustration < 64 && candidates.hasNext()) {
			final Coord next = candidates.next();
			assert level.grid.isInGrid(next);
			if (!level.grid.isInGrid(next)) {
				Global.errLog(Tags.GAME, "OOB coordinate: " + next + " in " + getClass().getSimpleName());
				continue;
			}
			final IMapCell dest = level.grid.getCellAt(next);
			if (solve(from, t, next, dest)) {
				addTeleportationInfo(c, t, next);
				return next;
			}
			frustration++;
		}
		return null;
	}

	/**
	 * @param from
	 *            Data extract from from.
	 * @return true if {@code from} is of type {@code U}
	 */
	protected abstract T extractFromTeleportationSource(IMapCell from);

	protected abstract boolean solve(IMapCell U, T t, Coord destCoord, IMapCell dest);

	protected abstract Iterable<Coord> getCandidateDestinations();

	protected abstract void addTeleportationInfo(Coord src, T t, Coord dest);

	/**
	 * @author smelC
	 * @param <T>
	 */
	static abstract class FloorTeleporter<T> extends ThingTeleporter<T> {

		protected FloorTeleporter(Game<?> game, Level<?> level, IAttackSolver<?> toPourInto) {
			super(game, level, toPourInto);
		}

		@Override
		protected final T extractFromTeleportationSource(IMapCell from) {
			switch (from.getMapCellKind()) {
			case CHASM:
			case WALL:
				return null;
			case FLOOR:
				return extractFromSourceFloor((IMapCell.Floor) from);
			}
			throw Utils.newUnmatchedMapCellKind(from);
		}

		protected abstract T extractFromSourceFloor(IMapCell.Floor floor);

		@Override
		protected final boolean solve(IMapCell src, T t, Coord destCoord, IMapCell dst) {
			switch (dst.getMapCellKind()) {
			case CHASM:
			case WALL:
				return false;
			case FLOOR:
				final IMapCell.Floor src_ = (IMapCell.Floor) src;
				return solve0(src_, t, destCoord);
			}
			throw Utils.newUnmatchedMapCellKind(dst);
		}

		protected abstract boolean solve0(IMapCell.Floor src, T t, Coord destCoord);

		@Override
		protected final Iterable<Coord> getCandidateDestinations() {
			return game.getGlobal().detailRNG.getRandomStartIterable(level.getWalkables(false));
		}

	}

	/**
	 * @author smelC
	 */
	static final class ItemTeleporter extends FloorTeleporter<Item> {

		ItemTeleporter(Game<?> game, Level<?> level, IAttackSolver<?> toPourInto) {
			super(game, level, toPourInto);
		}

		@Override
		protected Item extractFromSourceFloor(IMapCell.Floor floor) {
			final ItemOrTrap iot = floor.getOnFloor();
			if (iot == null)
				return null;
			else
				return iot.isItem() ? (Item) iot : null;
		}

		@Override
		protected boolean solve0(IMapCell.Floor src, Item t, Coord destCoord) {
			if (placement.placeItem(destCoord, t, false)) {
				src.remove(false, true, false);
				return true;
			} else
				return false;
		}

		@Override
		protected void addTeleportationInfo(Coord src, Item item, Coord dest) {
			final IMessages messages = game.getGlobal().messages;
			if (Boolean.TRUE.equals(level.visibleByPlayersFOV(src)))
				toPourInto.addInfo(messages.theThingTeleportsInABlueHaze(true, item, null));
			if (Boolean.TRUE.equals(level.visibleByPlayersFOV(dest)))
				toPourInto.addInfo(messages.theThingTeleportsInABlueHaze(false, item, null));
		}

	}

	/**
	 * @author smelC
	 */
	static final class BarrelTeleporter extends FloorTeleporter<BarrelKind> {

		BarrelTeleporter(Game<?> game, Level<?> level, IAttackSolver<?> toPourInto) {
			super(game, level, toPourInto);
		}

		@Override
		protected BarrelKind extractFromSourceFloor(IMapCell.Floor floor) {
			return floor.getBarrelKind();
		}

		@Override
		protected boolean solve0(IMapCell.Floor src, BarrelKind bk, Coord destCoord) {
			if (placement.placeBarrel(null, destCoord, bk, false)) {
				src.removeBarrel();
				return true;
			} else
				return false;
		}

		@Override
		protected void addTeleportationInfo(Coord src, BarrelKind bk, Coord dest) {
			final IMessages messages = game.getGlobal().messages;
			if (Boolean.TRUE.equals(level.visibleByPlayersFOV(src)))
				toPourInto.addInfo(messages.theThingTeleportsInABlueHaze(true, null, bk));
			if (Boolean.TRUE.equals(level.visibleByPlayersFOV(dest)))
				toPourInto.addInfo(messages.theThingTeleportsInABlueHaze(false, null, bk));
		}

	}
}
