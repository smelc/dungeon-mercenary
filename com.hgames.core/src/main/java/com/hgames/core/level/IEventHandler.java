package com.hgames.core.level;

import java.io.Serializable;

import com.hgames.core.game.Game;
import com.hgames.core.game.IGame;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.fiddle.Fiddled;
import com.hgames.core.item.Item;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * @param <T>
 *            The type of colors.
 */
// FIXME CH Add I as a type parameter
public interface IEventHandler<T> extends Serializable {

	/**
	 * An object is fiddled with when it's teleported, or pushed with a force runic,
	 * or pushed by the player (barrel). Callers of this method do not specify if
	 * the move was done already.
	 * 
	 * @param game
	 * @param level
	 * @param src
	 *            Where {@code fiddled} was initially
	 * @param fiddled
	 *            The thing being fiddled
	 * @param dest
	 *            The destination or {@code null} if falling to the next level.
	 */
	public <I extends ILevelIdentifier> void fiddle(Game<I, T> game, Level<T> level, Coord src, Fiddled fiddled,
			/* @Nullable */ Coord dest);

	/**
	 * Callback done right before {@code ae} moves to {@code cdest}. Followed soon
	 * by a call to {@link #postPlacement(Game, IAnimate, Coord, boolean)} with the
	 * Boolean being false.
	 * 
	 * <p>
	 * But beware that two successive calls to this method are done when swapping
	 * animates.
	 * </p>
	 * 
	 * @param game
	 * @param ae
	 * @param cdest
	 *            A valid move for {@code ae}.
	 */
	public <I extends ILevelIdentifier> void preMove(IGame<I, T> game, IAnimate ae, Coord cdest);

	/**
	 * Callback done right after {@code ae} move or placement. Beware that this call
	 * can change {@code ae}'s inventory.
	 * 
	 * <p>
	 * Beware that two calls to this method are done when swapping animates.
	 * </p>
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
	public <I extends ILevelIdentifier> void postPlacement(Game<I, T> game, IAnimate ae, Coord cdest,
			boolean placementOrMove);

	/**
	 * @param animate
	 * @param pickedUp
	 * @param where
	 */
	public <I extends ILevelIdentifier> void pickup(Game<I, T> game, Level<T> pickupLevel, IAnimate animate,
			Item pickedUp, Coord where);

	/**
	 * Callback done when {@code ae} is removed, after it has been effectively
	 * removed (from {@link Level}).
	 * 
	 * @param game
	 * @param ae
	 * @param kill
	 *            Whether {@code ae} is removed because it is being killed.
	 */
	public <I extends ILevelIdentifier> void removeAnimate(Game<I, T> game, IAnimate ae, boolean kill);

	/**
	 * This method is caller after every other method.
	 * 
	 * @return true if this should be removed, because it became obsolete.
	 */
	public boolean shouldBeRemoved();

	/**
	 * An handler that does nothing, to make it easier to find method
	 * implementations that do something.
	 * 
	 * @author smelC
	 * @param <T>
	 */
	public abstract class NopEventHandler<T> implements IEventHandler<T> {

		private static final long serialVersionUID = -6207664008073274938L;

		@Override
		public <I extends ILevelIdentifier> void fiddle(Game<I, T> game, Level<T> level, Coord src, Fiddled fiddled,
				Coord dest) {
			/* Nothing done */
		}

		@Override
		public <I extends ILevelIdentifier> void preMove(IGame<I, T> game, IAnimate ae, Coord cdest) {
			/* Nothing done */

		}

		@Override
		public <I extends ILevelIdentifier> void postPlacement(Game<I, T> game, IAnimate ae, Coord cdest,
				boolean placementOrMove) {
			/* Nothing done */

		}

		@Override
		public <I extends ILevelIdentifier> void pickup(Game<I, T> game, Level<T> pickupLevel, IAnimate animate,
				Item pickedUp, Coord where) {
			/* Nothing done */

		}

		@Override
		public <I extends ILevelIdentifier> void removeAnimate(Game<I, T> game, IAnimate ae, boolean kill) {
			/* Nothing done */

		}

	}
}
