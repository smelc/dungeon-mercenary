package com.hgames.core.level;

import java.util.List;

import com.hgames.core.game.IGame;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.pool.HPool;

import squidpony.squidmath.Coord;

/**
 * API to query/update the Field of View of instances of {@link Level}.
 * 
 * @author smelC
 */
public interface ILevelFovService {

	/** Method called after deserialization. */
	public void reinit( /* @Nullable */List<? extends IAnimate> players);

	/**
	 * If you wanna call such a method for an animate without knowing if it's a
	 * monster or player, call {@link LevelUtils#hasLOS(Level, IAnimate, Coord)} .
	 * 
	 * @return {@code true} if {@code c} is visible by players (using the latest
	 *         FOV), {@code false} if no; {@code null} if unknown.
	 */
	// FIXME CH I should check that the level's player is the receiving level
	public Boolean visibleByPlayersFOV(Coord c);

	/**
	 * If you wanna call such a method for an animate without knowing if it's a
	 * monster or player, call {@link LevelUtils#hasLOS(Level, IAnimate, Coord)} .
	 * 
	 * @return {@code true} if {@code (x, y)} is visible by players (using the
	 *         latest FOV), {@code false} if no; {@code null} if unknown.
	 */
	// FIXME CH I should check that the level's player is the receiving level
	public Boolean visibleByPlayersFOV(int x, int y);

	public /* @NUllable */ double[][] getPlayersFOV();

	// FIXME CH Rename me
	public double[][] fovOf(List<? extends IAnimate> animates);

	/**
	 * Unconditionally update the FOV of players.
	 * 
	 * @param players
	 */
	public void computePlayersFOV(List<? extends IAnimate> players);

	/**
	 * Updates the effect of lights on {@code animate}.
	 * 
	 * @param animate
	 * @param dest
	 *            Where {@code animate} is going (but it may not be there yet).
	 */
	public void refreshLightConsequences(IAnimate animate, Coord dest);

	/**
	 * Do not call this method carelessly, it is expensive.
	 * 
	 * @param game
	 * @param ae
	 *            A light source or an animate whose light sourcedness changed.
	 */
	public void requestColorLightsUpdate(IGame<?> game, IAnimate ae);

	/**
	 * Update the color lights if required.
	 * 
	 * @param pool
	 */
	// FIXME CH Rename me into updateColorLights
	public void updateLights(HPool pool);

	/**
	 * Dispose what can be disposed.
	 */
	public void free();
}
