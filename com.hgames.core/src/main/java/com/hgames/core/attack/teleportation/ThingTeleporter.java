package com.hgames.core.attack.teleportation;

import java.util.Iterator;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.attack.IAttackSolver;
import com.hgames.core.attack.SpellSolver;
import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.fiddle.Fiddled;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.level.Level;
import com.hgames.core.level.LightLevelPlacement;
import com.hgames.core.monster.MoverKind;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;

/**
 * For teleportation of monsters/players, see {@link SpellSolver}.
 * 
 * @author smelC
 * @param <T>
 *            The type of colors
 */
// XXX Maybe Movable could be used instead of T, or T extends Movable
// to benefit of methods in LevelExtras.
public abstract class ThingTeleporter<I extends ILevelIdentifier, T, U extends Fiddled> {

	protected final Game<I, T> game;
	protected final Level<I, T> level;
	protected final IAttackSolver<I, T> toPourInto;
	protected final LightLevelPlacement<I> placement;

	protected ThingTeleporter(Game<I, T> game, Level<I, T> level, IAttackSolver<I, T> toPourInto) {
		this.game = game;
		this.level = level;
		this.toPourInto = toPourInto;
		this.placement = new LightLevelPlacement<I>(game, level);
	}

	/**
	 * @param c
	 * @return Where the thing from {@code c} got teleported, or null.
	 */
	public final /* @Nullable */ Coord teleport(Coord c) {
		if (!level.grid.isInGrid(c))
			return null;
		final IMapCell from = level.grid.getCellAt(c);
		final U t = extractFromTeleportationSource(c, from);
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
				level.getEventHandler().fiddle(game, level, c, t, next);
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
	protected abstract /* @Nullable */ U extractFromTeleportationSource(Coord src, IMapCell atSrc);

	/**
	 * @param src
	 * @param atSrc
	 * @param srcCoord
	 * @param destCoord
	 * @param dest
	 * @return Whether teleportation could be done.
	 */
	protected abstract boolean solve(IMapCell src, U atSrc, Coord srcCoord, Coord destCoord, IMapCell dest);

	protected abstract Iterable<Coord> getCandidateDestinations(Coord src, U atSrc);

	/**
	 * Method called when {@code t} (at {@code src}) is successfully teleported to
	 * {@code dest}.
	 */
	protected abstract void addTeleportationInfo(Coord src, U t, Coord dest);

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
		case BARREL: case BOMB: case POISON: case POISONOUS_AREA: case TRAP:
			return;
		}
		throw Utils.newUnmatchedISE(attacker.getAttackerKind());
	}

	/**
	 * @author smelC
	 * @param <T>
	 *            The type of colors
	 * @param <U>
	 */
	public static abstract class FloorTeleporter<I extends ILevelIdentifier, T, U extends Fiddled>
			extends ThingTeleporter<I, T, U> {

		protected FloorTeleporter(Game<I, T> game, Level<I, T> level, IAttackSolver<I, T> toPourInto) {
			super(game, level, toPourInto);
		}

		@Override
		protected final U extractFromTeleportationSource(Coord __, IMapCell from) {
			switch (from.getMapCellKind()) {
			case CHASM:
			case WALL:
				return null;
			case FLOOR:
				return extractFromSourceFloor((IMapCell.Floor) from);
			}
			throw Utils.newUnmatchedMapCellKind(from);
		}

		protected abstract U extractFromSourceFloor(IMapCell.Floor floor);

		@Override
		protected final boolean solve(IMapCell src, U t, Coord srcCoord, Coord destCoord, IMapCell dst) {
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
		protected abstract boolean solve0(Coord srcCoord, IMapCell.Floor src, U t, Coord destCoord);

		@Override
		protected final Iterable<Coord> getCandidateDestinations(Coord __, U t) {
			/* We use the WALKER MoverKind as this is **Floor**Teleporter */
			return game.getStableRNG().getRandomStartIterable(level.getWalkables(MoverKind.WALKER));
		}

	}
}
