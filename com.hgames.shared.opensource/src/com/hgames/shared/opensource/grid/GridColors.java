package com.hgames.shared.opensource.grid;

import squidpony.SColor;

import com.google.common.collect.ImmutableList;

/**
 * @author Clément Hurlin
 */
public class GridColors {

	protected final ImmutableList<SColor> wallsColors;

	public GridColors(SColor... colors) {
		final ImmutableList.Builder<SColor> b = ImmutableList.builder();
		for (SColor color : colors)
			b.add(color);
		this.wallsColors = b.build();
	}

	/**
	 * @return The possible colors of the walls.
	 */
	public ImmutableList<SColor> getWallsColors() {
		return wallsColors;
	}
}
