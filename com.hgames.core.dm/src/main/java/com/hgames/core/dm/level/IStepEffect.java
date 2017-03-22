package com.hgames.core.dm.level;

import java.io.Serializable;

import com.hgames.core.dm.game.IGame;
import com.hgames.core.dm.gridelement.IAnimate;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface IStepEffect extends Serializable {

	/**
	 * Callback done right before {@code ae} moves to {@code cdest}.
	 * 
	 * @param game
	 * @param ae
	 * @param cdest
	 *            A valid move for {@code ae}.
	 */
	public void preMove(IGame<?> game, IAnimate ae, Coord cdest);

	/**
	 * Callback done right after {@code ae} move. Beware that this call can
	 * change {@code ae}'s inventory.
	 * 
	 * @param game
	 * @param ae
	 * @param cdest
	 *            The move's destination.
	 */
	public void postMove(IGame<?> game, IAnimate ae, Coord cdest);

	/**
	 * This method is called after {@link #postMove(IGame, IAnimate, Coord)}.
	 * 
	 * @return true if this should be removed, because it became obsolete.
	 */
	public boolean shouldBeRemoved();
}
