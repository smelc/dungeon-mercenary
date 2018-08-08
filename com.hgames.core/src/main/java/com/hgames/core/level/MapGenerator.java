package com.hgames.core.level;

import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 */
public interface MapGenerator<I extends ILevelIdentifier> {

	public DungeonGenerator getDungeonGenerator(I depth);

	/**
	 * @param dgen
	 *            A generator returned by {@link #getDungeonGenerator(int)}.
	 * @return The dungeon built.
	 * @throws UnbuildableLevel
	 */
	public DungeonPrepper getDungeonPrepper(DungeonGenerator dgen) throws UnbuildableLevel;

	public int getWaterPercentage(I depth);

	public int getGrassPercentage(I depth);

	public int getHighGrassPercentage(I depth);

	public int getDoorsPercentage(I depth);

	/**
	 * @param depth
	 * @return An array as long as the number of chasms requested, with the
	 *         percentage of the map they should fill.
	 */
	public /* @Nullable */ int[] getChasms(I depth);
}
