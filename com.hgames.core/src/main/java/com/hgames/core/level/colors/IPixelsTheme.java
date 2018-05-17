package com.hgames.core.level.colors;

import com.hgames.core.backend.tiles.Tile;

/**
 * @author smelC
 */
public interface IPixelsTheme {

	/**
	 * @param tile
	 * @return A tile for which {@link Tile#isThemeDependent()} doesn't hold
	 */
	public Tile interpret(Tile tile);

}
