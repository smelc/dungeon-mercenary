package com.hgames.core.level;

import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.rhogue.generation.map.DungeonGenerator;

import squidpony.squidgrid.mapping.styled.TilesetType;

/**
 * @author smelC
 */
public interface MapGenerator {

	public DungeonGenerator getDungeonGenerator(int depth);

	/**
	 * @param dgen
	 *            A generator returned by {@link #getDungeonGenerator(int)}.
	 * @return The dungeon built.
	 * @throws UnbuildableLevel
	 */
	public DungeonPrepper getDungeonPrepper(DungeonGenerator dgen) throws UnbuildableLevel;

	public /* @Nullable */ TilesetType getTilesetType(int depth);

	public int getWaterPercentage(int depth);

	public int getGrassPercentage(int depth);

	public int getHighGrassPercentage(int depth);

	public int getDoorsPercentage(int depth);

	/**
	 * @param depth
	 * @return An array as long as the number of chasms requested, with the
	 *         percentage of the map they should fill.
	 */
	public /* @Nullable */ int[] getChasms(int depth);
}
