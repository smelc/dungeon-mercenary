package com.hgames.core.game;

import com.hgames.core.game.Game.PlayerChangeLevelException;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.core.level.Movable;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * @param <T>
 *            The type of colors
 */
public interface IGameMoveService<I extends ILevelIdentifier, T> {

	/**
	 * This method is NOT for a swoop.
	 * 
	 * @param animate
	 * @param where
	 */
	public void jumpToNextLevel(IAnimate animate, Coord where);

	/**
	 * To make an element fall to the next level, use
	 * {@link #makeFallToNextLevel(Level, Movable, Coord, Coord)} .
	 * 
	 * @param animate
	 * @param swoop
	 *            Whether it's a monster swooping from a neighbor level.
	 */
	public void makeMonsterFallToNextLevel(IAnimate animate, boolean swoop);

	/**
	 * Note: the player can die during this method call. This method is NOT for a
	 * swoop.
	 * 
	 * @param fallingFrom
	 * @param toAdd
	 * @param dest
	 *            Where {@code toAdd} must be added (approximately).
	 * @param locationToRemoveFrom
	 *            The location at which to remove {@code toAdd} from
	 *            {@code fallingFrom}, or null.
	 * @throws PlayerChangeLevelException
	 */
	public void makeFallToNextLevel(Level<I, T> fallingFrom, Movable toAdd, Coord dest, Coord locationToRemoveFrom)
			throws PlayerChangeLevelException;

	/**
	 * Swaps the positions of {@code a1} and {@code a2}.
	 * 
	 * @param a1
	 * @param a2
	 * @return Whether the swap could be done.
	 */
	public boolean swap(IAnimate a1, IAnimate a2, boolean dry);

}
