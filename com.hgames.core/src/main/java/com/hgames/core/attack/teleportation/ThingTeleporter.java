package com.hgames.core.attack.teleportation;

import java.util.Iterator;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.attack.IAttackSolver;
import com.hgames.core.attack.IAttacker;
import com.hgames.core.attack.SpellSolver;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.fiddle.Fiddled;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.level.Level;
import com.hgames.core.level.LightLevelPlacement;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IMessageService;

import squidpony.squidmath.Coord;

/**
 * For teleportation of monsters/players, see {@link SpellSolver}.
 * 
 * @author smelC
 */
// XXX Maybe Movable could be used instead of T, or T extends Movable
// to benefit of methods in LevelExtras.
public abstract class ThingTeleporter<T extends Fiddled> {

	protected final Game<?> game;
	protected final Level<?> level;
	protected final IAttackSolver toPourInto;
	protected final LightLevelPlacement placement;

	protected ThingTeleporter(Game<?> game, Level<?> level, IAttackSolver toPourInto) {
		this.game = game;
		this.level = level;
		this.toPourInto = toPourInto;
		this.placement = new LightLevelPlacement(game, level);
	}

	/**
	 * @param c
	 * @return Where the thing from {@code c} got teleported, or null.
	 */
	public final /* @Nullable */ Coord teleport(Coord c) {
		if (!level.grid.isInGrid(c))
			return null;
		final IMapCell from = level.grid.getCellAt(c);
		final T t = extractFromTeleportationSource(c, from);
		if (t == null)
			return null;
		final Iterator<Coord> candidates = getCandidateDestinations(c, t).iterator();
		int frustration = 0;
		while (frustration < 64 && candidates.hasNext()) {
			final Coord next = candidates.next();
			assert level.grid.isInGrid(next);
			if (!level.grid.isInGrid(next)) {
				Global.errLog(Tags.GAME, "OOB coordinate: " + next + " in " + getClass().getSimpleName());
				continue;
			}
			final IMapCell dest = level.grid.getCellAt(next);
			if (solve(from, t, c, next, dest)) {
				addTeleportationInfo(c, t, next);
				return next;
			}
			frustration++;
		}
		addTeleportationFailure(c);
		return null;
	}

	/**
	 * @param src
	 *            Where {@code atSrc} is.
	 * @param atSrc
	 *            The source cell.
	 * @return What to teleport if possible, null otherwise.
	 */
	protected abstract /* @Nullable */ T extractFromTeleportationSource(Coord src, IMapCell atSrc);

	/**
	 * @param src
	 * @param atSrc
	 * @param srcCoord
	 * @param destCoord
	 * @param dest
	 * @return Whether teleportation could be done.
	 */
	protected abstract boolean solve(IMapCell src, T atSrc, Coord srcCoord, Coord destCoord, IMapCell dest);

	protected abstract Iterable<Coord> getCandidateDestinations(Coord src, T atSrc);

	/**
	 * Method called when {@code t} (at {@code src}) is successfully teleported to
	 * {@code dest}.
	 */
	protected abstract void addTeleportationInfo(Coord src, T t, Coord dest);

	/**
	 * Method called when the thing at {@code src} could not be teleported.
	 */
	protected final void addTeleportationFailure(@SuppressWarnings("unused") Coord src) {
		final IAttacker attacker = toPourInto.getAttacker();
		switch (attacker.getAttackerKind()) {
		case ANIMATE_ELEMENT:
			final IMessageService ms = game.getMessageService();
			ms.write(game.getMessages().theSpellHasNoEffect((IAnimate) attacker, SpellKind.TELEPORTATION));
			return;
		case BARREL:
		case BOMB:
		case POISON:
			return;
		}
		throw Utils.newUnmatchedISE(attacker.getAttackerKind());
	}

	/**
	 * @author smelC
	 * @param <T>
	 */
	public static abstract class FloorTeleporter<T extends Fiddled> extends ThingTeleporter<T> {

		protected FloorTeleporter(Game<?> game, Level<?> level, IAttackSolver toPourInto) {
			super(game, level, toPourInto);
		}

		@Override
		protected final T extractFromTeleportationSource(Coord __, IMapCell from) {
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
		protected final boolean solve(IMapCell src, T t, Coord srcCoord, Coord destCoord, IMapCell dst) {
			switch (dst.getMapCellKind()) {
			case CHASM:
			case WALL:
				return false;
			case FLOOR:
				final IMapCell.Floor src_ = (IMapCell.Floor) src;
				return solve0(srcCoord, src_, t, destCoord);
			}
			throw Utils.newUnmatchedMapCellKind(dst);
		}

		/**
		 * @param srcCoord
		 * @param src
		 * @param t
		 * @param destCoord
		 * @return Whether teleportation could be done.
		 */
		protected abstract boolean solve0(Coord srcCoord, IMapCell.Floor src, T t, Coord destCoord);

		@Override
		protected final Iterable<Coord> getCandidateDestinations(Coord __, T t) {
			return game.getGlobal().detailRNG.getRandomStartIterable(level.getWalkables(false));
		}

	}
}
