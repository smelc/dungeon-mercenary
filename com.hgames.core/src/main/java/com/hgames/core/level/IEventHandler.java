package com.hgames.core.level;

import java.io.Serializable;

import com.hgames.core.game.Game;
import com.hgames.core.game.IGame;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.fiddle.Fiddled;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.item.Item;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * @param <T>
 *            The type of colors.
 */
public interface IEventHandler<I extends ILevelIdentifier, T> extends Serializable {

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
	public void fiddle(Game<I, T> game, Level<I, T> level, Coord src, Fiddled fiddled,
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
	 * @param placementOrMove
	 *            Whether this is a placement-only event (arrival in level) or a
	 *            move.
	 */
	public void preMove(Game<I, T> game, IAnimate ae, Coord cdest, boolean placementOrMove);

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
	public void postPlacement(Game<I, T> game, IAnimate ae, Coord cdest,
			boolean placementOrMove);

	/**
	 * @param animate
	 * @param pickedUp
	 * @param where
	 */
	public void pickup(Game<I, T> game, Level<I, T> pickupLevel, IAnimate animate,
			Item pickedUp, Coord where);

	/**
	 * Callback done when {@code animate} is removed, after it has been effectively
	 * removed (from {@link Level}).
	 * 
	 * @param game
	 * @param animate
	 * @param kill
	 *            Whether {@code ae} is removed because it is being killed.
	 */
	public void removeAnimate(Game<I, T> game, IAnimate animate, boolean kill);

	/** Callback done when cell {@code mc} at {@code (mapx, mapy)} becomes known to the player.
	 * Beware that this is called while drawing the level so don't go crazy in there */
	public void revealed(Game<I, T> game, IMapCell mc, int mapx, int mapy);

	/**
	 * This method is caller after every other method.
	 * 
	 * @return true if this should be removed, because it became obsolete.
	 */
	public boolean shouldBeRemoved();

	/**
	 * Callback done when the door at {@code coord} has been unlocked by {@code animate}
	 * 
	 * @param game
	 * @param element
	 * @param coord
	 * @param door
	 */
	public void unlocked(Game<I, T> game, IAnimate element, Coord coord, IDoor door);

	/**
	 * An handler that does nothing, to make it easier to find method
	 * implementations that do something.
	 * 
	 * @author smelC
	 * @param <T>
	 */
	public abstract class NopEventHandler<I extends ILevelIdentifier, T> implements IEventHandler<I, T> {

		private static final long serialVersionUID = -6207664008073274938L;

		@Override
		public void fiddle(Game<I, T> game, Level<I, T> level, Coord src, Fiddled fiddled,
				Coord dest) {
			/* Nothing done */
		}

		@Override
		public void preMove(Game<I, T> game, IAnimate ae, Coord cdest, boolean placementOrMove) {
			/* Nothing done */
		}

		@Override
		public void postPlacement(Game<I, T> game, IAnimate ae, Coord cdest,
				boolean placementOrMove) {
			/* Nothing done */

		}

		@Override
		public void pickup(Game<I, T> game, Level<I, T> pickupLevel, IAnimate animate,
				Item pickedUp, Coord where) {
			/* Nothing done */

		}

		@Override
		public void removeAnimate(Game<I, T> game, IAnimate ae, boolean kill) {
			/* Nothing done */
		}

		@Override
		public void revealed(Game<I, T> game, IMapCell mc, int mapx, int mapy) {
			/* Nothing done */
		}

		@Override
		public void unlocked(Game<I, T> game, IAnimate element, Coord coord, IDoor door) {
			/* Nothing done */
		}

	}
}
