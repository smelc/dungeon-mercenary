package com.hgames.core.level;

import com.hgames.rhogue.generation.map.dungeon.flood.FloodFill;

/**
 * The instance of {@link FloodFill} that I should use for {@link Level}.
 * 
 * @author smelC
 */
public abstract class LevelFloodFill extends FloodFill {

	protected final Level<?, ?> level;

	public LevelFloodFill(Level<?, ?> level) {
		super(level.getWidth(), level.getHeight());
		this.level = level;
	}

}
