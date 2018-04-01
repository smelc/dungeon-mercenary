package com.hgames.core.level;

import java.util.Collection;
import java.util.List;

import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemNCoord;
import com.hgames.core.pool.HPool;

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
public interface ILevelAddService<T> {

	/**
	 * @return Where {@code ae} got put, or null.
	 */
	public /* @Nullable */ Coord addAnimateCloseToOrAtRandomLocation(Game<T> game, boolean initial, IRNG stable,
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
	public /* @Nullable */ Coord addAnimateElementAtOrFallback(/* @Nullable */ Game<T> game, boolean initial,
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
	public /* @Nullable */ Coord addAnimateElementAtOrFallback(/* @Nullable */ Game<T> game, boolean initial,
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
	public /* @Nullable */ Coord addAnimateElementAt(/* @Nullable */ Game<T> game, boolean initial, IAnimate ae,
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
	public /* @Nullable */ Coord addAnimateElementAtRandomLocation(/* @Nullable */ Game<T> game, boolean initial,
			IAnimate ae, IRNG stable, boolean dry);

	/** @return The number of barrel(s) placed */
	public int addBarrels(/* @Nullable */ HPool pool, IRNG stable, IRNG detail, List<? extends BarrelNCoord> barrels,
			/* @Nullable */ PlacementFallbackStrategy strategy, boolean dry);

	public boolean addBarrelCloseTo(IRNG stable, IRNG detail, BarrelKind bk, Coord where, boolean dry);

	/** @return The number of item(s) placed */
	public int addItems(/* @Nullable */ HPool pool, IRNG stable, IRNG detail, List<? extends ItemNCoord> items,
			boolean checkForbiddenPlacement, /* @Nullable */ PlacementFallbackStrategy strategy, boolean dry);

	public boolean addItemCloseTo(IRNG stable, IRNG detail, Item item, Coord destination, boolean dry);

	public boolean isPlacementForbidden(Coord c);
}