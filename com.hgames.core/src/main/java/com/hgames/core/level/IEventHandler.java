package com.hgames.core.level;

import java.io.Serializable;

import com.hgames.core.game.Game;
import com.hgames.core.game.IGame;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * @param <T>
 *            The type of colors.
 */
public interface IEventHandler<T> extends Serializable {

	/**
	 * Callback done right before {@code ae} moves to {@code cdest}.
	 * 
	 * @param game
	 * @param ae
	 * @param cdest
	 *            A valid move for {@code ae}.
	 */
	public void preMove(IGame<T> game, IAnimate ae, Coord cdest);

	/**
	 * Callback done right after {@code ae} move or placement. Beware that this call
	 * can change {@code ae}'s inventory.
	 * 
	 * @param game
	 * @param ae
	 * @param cdest
	 *            The move's destination.
	 * @param placementOrMove
	 *            Whether this is a placement-only event (arrival in level) or a
	 *            move (in which case {@link #preMove(IGame, IAnimate, Coord)} was
	 *            called before).
	 */
	public void postPlacement(Game<T> game, IAnimate ae, Coord cdest, boolean placementOrMove);

	/**
	 * @param animate
	 * @param pickedUp
	 * @param where
	 */
	public void pickup(Game<T> game, Level<T> pickupLevel, IAnimate animate, Item pickedUp, Coord where);

	/**
	 * Callback done when {@code ae} is removed, after it has been effectively
	 * removed (from {@link Level}).
	 * 
	 * @param game
	 * @param ae
	 * @param kill
	 *            Whether {@code ae} is removed because it is being killed.
	 */
	public void removeAnimate(Game<T> game, IAnimate ae, boolean kill);

	/**
	 * This method is called after {@link #postPlacement(Game, IAnimate, Coord)}.
	 * 
	 * @return true if this should be removed, because it became obsolete.
	 */
	public boolean shouldBeRemoved();
}
