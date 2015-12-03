package com.hgames.shared.level;

import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.grid.ILevelColors;
import com.hgames.shared.item.IItemGenerator;
import com.hgames.shared.monster.IMonsterGenerator;

/**
 * How to build a {@link Level} according to its depth. Starting depth is
 * {@link Level#STARTING_DEPTH}.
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
	public ILevelColors.Builder getGridColors(int depth);

	/**
	 * @param depth
	 * @return How to generate monsters in a level at {@code depth}.
	 */
	public IMonsterGenerator getMonsterGenerator(int depth);

	/**
	 * @param depth
	 * @return How to generate items in a level at {@code depth}.
	 */
	public IItemGenerator getItemGenerator(int depth);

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

	public int getWaterPercentage();

	public int getGrassPercentage(int depth);

	public int getDoorsPercentage(int depth);

	/**
	 * @return The time (in milliseconds) between two refreshes of the moving
	 *         decorations.
	 */
	public long getDecorationWaitingTime(int depth);

	/**
	 * @return The approximate desired number of monsters at {@code depth}.
	 */
	public int getNumberOfMonsters(int depth);

	public int getNumberOfChests(int depth);

	/**
	 * @param depth
	 * @return The number of corpses initially buried in
	 *         {@link com.hgames.shared.gridelement.IStackedGridElements.Stackable}
	 *         's "below" location.
	 */
	public int getNumberOfCorpses(int depth);

	/**
	 * @param depth
	 * @return Whether to place a rack of items at the start.
	 */
	public boolean placeStartingRack(int depth);

}
