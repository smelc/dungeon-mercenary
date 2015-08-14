package com.hgames.shared.opensource.grid;

import squidpony.SColor;

import com.google.common.collect.ImmutableList;

/**
 * @author Clément Hurlin
 */
public class GridColors {

	protected final ImmutableList<SColor> wallsBG;

	protected static final ImmutableList<SColor> wallsFG = ImmutableList.of(SColor.WHITE);
	protected static final ImmutableList<SColor> watersFG = ImmutableList.of(SColor.BLUE, new SColor(6, 162,
			232), new SColor(43, 189, 255), new SColor(43, 155, 255));

	public GridColors(SColor... wallsBG) {
		final ImmutableList.Builder<SColor> b = ImmutableList.builder();
		for (SColor color : wallsBG)
			b.add(color);
		this.wallsBG = b.build();
	}

	/**
	 * @return The possible background colors of the walls.
	 */
	public ImmutableList<SColor> getWallsBG() {
		return wallsBG;
	}

	/**
	 * @return The possible foreground colors of the walls.
	 */
	public ImmutableList<SColor> getWallsFG() {
		return wallsFG;
	}
}
