package com.hgames.andmyaxe;

import squidpony.SColor;

import com.google.common.collect.ImmutableList;
import com.hgames.shared.opensource.grid.IGridColors;

/**
 * @author Clément Hurlin
 */
public class AMAColors {

	// protected static final ImmutableList<SColor> watersFG =
	// ImmutableList.of(SColor.BLUE, new SColor(6, 162,
	// 232), new SColor(43, 189, 255), new SColor(43, 155, 255));

	/**
	 * Colors of the first levels.
	 */
	public static final IGridColors COPPER_THEME = new IGridColors.Impl(
	/* Walls foreground */
	ImmutableList.of(SColor.WHITE),
	/* Walls backgrounds */
	ImmutableList.of(new SColor(103, 20, 20), new SColor(92, 28, 28), new SColor(74, 37, 37), new SColor(84,
			18, 18)),
	/* Empty cells foreground */
	ImmutableList.of(SColor.WHITE, new SColor(218, 216, 214), new SColor(231, 229, 226), new SColor(240, 240,
			240)),
	/* Empty cells backgrounds */
	ImmutableList.of(new SColor(37, 25, 0), new SColor(45, 28, 1), new SColor(50, 29, 2), new SColor(56, 32,
			3)));

}
