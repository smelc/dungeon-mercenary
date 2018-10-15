package com.hgames.core.level.colors;

import com.hgames.core.backend.tiles.Tile;

/**
 * @author smelC
 */
public interface IPixelsTheme {

	public ColorTheme getColorTheme();

	/**
	 * @param tile
	 * @return The interpretation of {@code tile} according to this theme
	 */
	public Tile interpret(Tile tile);

}
