package com.hgames.shared.level;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidgrid.mapping.styled.TilesetType;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public interface MapGenerator {

	public char[][] getRawMap(RNG stable, int depth);

	public @Nullable TilesetType getTilesetType(int depth);

	public int getWaterPercentage();

	public int getGrassPercentage(int depth);

	public int getDoorsPercentage(int depth);

}
