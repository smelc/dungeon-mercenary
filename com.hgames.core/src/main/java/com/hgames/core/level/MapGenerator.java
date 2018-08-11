package com.hgames.core.level;

import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public interface MapGenerator<I extends ILevelIdentifier> {

	public DungeonGenerator getDungeonGenerator(IRNG stable, I depth);

	/**
	 * @param dgen
	 *            A generator returned by {@link #getDungeonGenerator(int)}.
	 * @return The dungeon built.
	 * @throws UnbuildableLevel
	 */
	public DungeonPrepper getDungeonPrepper(DungeonGenerator dgen) throws UnbuildableLevel;
}
