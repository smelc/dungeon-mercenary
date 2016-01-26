package com.hgames.shared.level;

import com.hgames.shared.grid.IGridConfiguration;

import squidpony.squidgrid.mapping.styled.TilesetType;

/**
 * @author smelC
 */
public interface MapGenerator {

	public char[][] getRawMap(IGridConfiguration config, int depth);

	public /*@Nullable*/ TilesetType getTilesetType(int depth);

	public int getWaterPercentage(int depth);

	public int getGrassPercentage(int depth);

	public int getDoorsPercentage(int depth);

}
