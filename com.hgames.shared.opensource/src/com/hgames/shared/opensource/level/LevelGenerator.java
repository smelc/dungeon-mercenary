package com.hgames.shared.opensource.level;

import com.hgames.shared.opensource.grid.GridConfiguration;
import com.hgames.shared.opensource.grid.IGridColors;

/**
 * How to build a {@link Level} according to its depth.
 * 
 * @author Clément Hurlin
 */
public interface LevelGenerator {

	public GridConfiguration getGridConfig(int depth);

	/**
	 * @param depth
	 * @return The colors for a level at {@code depth}.
	 */
	public IGridColors getGridColors(int depth);

}
