package com.hgames.shared.opensource.level;

import com.hgames.shared.opensource.grid.GridColors;
import com.hgames.shared.opensource.grid.GridConfiguration;

/**
 * How to build a {@link Level} according to its depth.
 * 
 * @author Clément Hurlin
 */
public interface LevelGenerator {

	public GridConfiguration getGridConfig(int depth);

	public GridColors getGridColors(int depth);

}
