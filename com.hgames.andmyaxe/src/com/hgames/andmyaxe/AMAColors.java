package com.hgames.andmyaxe;

import java.awt.Color;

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
	ImmutableList.of(Color.WHITE),
	/* Walls backgrounds */
	ImmutableList.of(new Color(103, 20, 20), new Color(92, 28, 28), new Color(74, 37, 37), new Color(84, 18,
			18)),
	/* Empty cells foreground */
	ImmutableList.of(Color.WHITE, new Color(218, 216, 214), new Color(231, 229, 226),
			new Color(240, 240, 240)),
	/* Empty cells backgrounds */
	ImmutableList.of(new Color(37, 25, 0), new Color(45, 28, 1), new Color(50, 29, 2), new Color(56, 32, 3)),
	/* Lit walls foreground */
	ImmutableList.of(Color.white, new Color(255, 197, 152), new Color(255, 181, 62),
			new Color(248, 152, 51), new Color(255, 245, 100)));
}
