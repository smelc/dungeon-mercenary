package com.hgames.shared.opensource.level;

import com.hgames.shared.opensource.grid.IGridColors;
import com.hgames.shared.opensource.grid.IGridConfiguration;

/**
 * How to build a {@link Level} according to its depth.
 * 
 * @author Clément Hurlin
 */
public interface LevelGenerator {

	/**
	 * @param depth
	 * @return The configuration of a grid at {@code depth}.
	 */
	public IGridConfiguration getGridConfig(int depth);

	/**
	 * @param depth
	 * @return The colors for a level at {@code depth}.
	 */
	public IGridColors getGridColors(int depth);

	/**
	 * @return A number between {@code 0} (inclusive) and {@code 1} (inclusive),
	 *         indicating the ratio of torches to put. The number of torches
	 *         will be the number of walls adjacent to a walkable cell, times
	 *         this number.
	 */
	public double getTorchDistribution();

	/**
	 * @return The distance to which the torches' light go.
	 */
	public double getTorchesRadius();

	/**
	 * @return The time (in milliseconds) between two refreshes of the moving
	 *         decorations.
	 */
	public long getDecorationWaitingTime(int depth);
}
