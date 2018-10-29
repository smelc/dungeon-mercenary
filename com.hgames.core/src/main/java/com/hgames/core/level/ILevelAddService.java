package com.hgames.core.level;

import java.util.Collection;
import java.util.List;

import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemNCoord;
import com.hgames.core.monster.MoverKind;
import com.hgames.core.pool.HPool;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * Methods to add stuff to instances of {@link Level}.
 * 
 * @author smelC
 * @param <T>
 *            The type of colors
 */
public interface ILevelAddService<I extends ILevelIdentifier, T> {

	/**
	 * @return Where {@code ae} got put, or null.
	 */
	public /* @Nullable */ Coord addAnimateCloseToOrAtRandomLocation(Game<I, T> game,
			boolean initial, IRNG stable,
			IAnimate animate, Coord where);

	/**
	 * @param game
	 *            Can only be null if {@code initial} holds (in which case
	 *            {@link IEventHandler handlers} aren't notified).
	 * @param alts
	 *            The allowed coords besides {@code c}, before using the fallback.
	 * @param checkForbiddenPlacement
	 *            Whether to forbid locked rooms, prisoner rooms, etc.
	 * @param dry
	 *            {@code true} if this call should just check conditions.
	 * @return Where {@code ae} got put, or null.
	 */
	public /* @Nullable */ Coord addAnimateElementAtOrFallback(
			/* @Nullable */ Game<I, T> game, boolean initial,
			IAnimate ae, Coord c, IRNG stable, /* @Nullable */ Collection<? extends Coord> alts,
			boolean checkForbiddenPlacement, boolean dry);

	/**
	 * @param game
	 *            Can only be null if {@code initial} holds (in which case
	 *            {@link IEventHandler handlers} aren't notified).
	 * @param alts
	 *            The allowed directions around {@code c}, before using the
	 *            fallback.
	 * @param dry
	 *            {@code true} if this call should just check conditions.
	 * @return Where {@code ae} got put, or null.
	 */
	public /* @Nullable */ Coord addAnimateElementAtOrFallback(
			/* @Nullable */ Game<I, T> game, boolean initial,
			IAnimate ae, Coord c, IRNG stable, Direction[] alts, boolean dry);

	/**
	 * This method places {@code ae} at {@code c}, or a cell adjacent to {@code c}
	 * (if alts is non-null). {@code ae} can be a player or a monster. This method
	 * mutes {@code ae}'s location if it returns {@code true}.
	 * 
	 * <p>
	 * If you're moving an element, prefer calling
	 * {@link Level#move(Game, IAnimate, Coord)}.
	 * </p>
	 * 
	 * @param game
	 *            Can only be null if {@code initial} holds (in which case
	 *            {@link IEventHandler handlers} aren't notified).
	 * @param ae
	 * @param c
	 * @param alts
	 *            The alternative to use from {@code c} if can't place at {@code c}.
	 *            {@code null} for none.
	 * @param dry
	 *            {@code true} if this call should just check conditions.
	 * @return Where {@code ae} got put, or null.
	 */
	public /* @Nullable */ Coord addAnimateElementAt(/* @Nullable */ Game<I, T> game,
			boolean initial, IAnimate ae,
			Coord c, /* @Nullable */ Direction[] alts, boolean dry);

	/**
	 * This method places {@code ae} at a random cell in {@code this}. This method
	 * mutes {@code ae}'s location if it returns {@code true}.
	 * 
	 * <p>
	 * This method always checks {@link #isPlacementForbidden(Coord)}.
	 * </p>
	 * 
	 * @param game
	 *            Can only be null if {@code initial} holds (in which case
	 *            {@link IEventHandler handlers} aren't notified).
	 * @param ae
	 * @return Where {@code ae} got put, or null.
	 */
	public /* @Nullable */ Coord addAnimateElementAtRandomLocation(
			/* @Nullable */ Game<I, T> game, boolean initial,
			IAnimate ae, IRNG stable, boolean dry);

	/**
	 * In dry mode, the positions are recorded in 'animates'. If 'dry' holds, even
	 * if false is returned; positions may have been changed.
	 * 
	 * @param game
	 *            Can only be null if {@code initial} holds (in which case
	 *            {@link IEventHandler handlers} aren't notified).
	 * @param candidate
	 *            Where to place the animates
	 * @param animates
	 *            The animates to place
	 * @param dry
	 * @return Whether {@code animates} could be placed in {@code candidate}
	 */
	public boolean addAnimates(/* @Nullable */ Game<I, T> game, boolean initial, HPool pool, IRNG stable, Zone candidate,
			List<IAnimate> animates, boolean dry);

	/** @return The number of barrel(s) placed */
	public int addBarrels(/* @Nullable */ HPool pool, IRNG stable, IRNG detail, List<? extends BarrelNCoord> barrels,
			/* @Nullable */ PlacementFallbackStrategy strategy, boolean dry);

	public boolean addBarrelCloseTo(IRNG stable, IRNG detail, BarrelKind bk, Coord where, boolean dry);

	/**
	 * @param game
	 *            Can only be null if {@code initial} holds (in which case
	 *            {@link IEventHandler handlers} aren't notified).
	 * @param center
	 *            Where to place the animates
	 * @param shuffle
	 *            Whether to shuffle {@code around}
	 * @param around
	 *            The directions around {@code center} to place animates
	 * @param initial
	 *            Whether this is during building of the level or later on.
	 * @param animates
	 *            The animates to place. Can be {@code null} if {@code dry} holds.
	 *            In the latter case, {@code movek} MUST be non null.
	 * @param movek
	 *            The kind of all animates. Can be null if {@code animates} is non
	 *            null.
	 * @param nbAnimates
	 *            The number of animates to put. Only required when {@code animates}
	 *            is null.
	 * @param acc
	 *            Where to record the positions where monsters are placed, or null.
	 *            Modified even if {@code dry} holds!
	 * @param dry
	 *            {@code false} to actually do something
	 * @return The number of members of {@code animates} placed
	 */
	public int addGroupAt(/* @Nullable */ Game<I, T> game, Coord center, boolean shuffle,
			Direction[] around,
			boolean initial, /* @Nullable */ List<IAnimate> animates, /* @Nullable */ MoverKind movek, int nbAnimates,
			/* @Nullable */ Collection<Coord> acc, boolean dry);

	/** @return The number of item(s) placed */
	public int addItems(/* @Nullable */ HPool pool, IRNG stable, IRNG detail, List<? extends ItemNCoord> items,
			boolean checkForbiddenPlacement, /* @Nullable */ PlacementFallbackStrategy strategy, boolean dry);

	/** Place item at {@code destination} or around it */
	public boolean addItemCloseTo(IRNG stable, IRNG detail, Item item, Coord destination, boolean dry);

	/**
	 * @param movek
	 * @param initial
	 *            Whether this is the level's initial creation ({@code true}). In
	 *            this case placement is more restrictive.
	 * @param c
	 * @return Whether {@code movek} can be added at {@code c}.
	 */
	public boolean tryAddAnimate(MoverKind movek, boolean initial, Coord c);

	public boolean isPlacementForbidden(Coord c);
}