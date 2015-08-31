package com.hgames.andmyaxe;

import java.awt.Color;

import com.google.common.collect.ImmutableList;
import com.hgames.shared.color.Colors;
import com.hgames.shared.grid.IGridColors;

/**
 * @author Clément Hurlin
 */
public class AMAColors {

	private static final int start = 2;
	private static final int increase = 5;

	private static Color[] computeLights(Color stem) {
		final Color[] result = new Color[10];
		result[0] = Colors.setAlpha(stem, start);
		for (int i = 1; i < 10; i++)
			result[i] = Colors.addAlpha(result[i - 1], increase);

		return result;
	}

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
	ImmutableList.of(Color.white, new Color(255, 197, 152), new Color(255, 181, 62), new Color(248, 152, 51),
			new Color(255, 245, 100)),
	/* Lighting */
	ImmutableList.of(computeLights(new Color(255, 247, 0)), computeLights(new Color(255, 217, 0)),
			computeLights(new Color(255, 133, 0))));

	public static final IGridColors GRAY_CASTLE_THEME = new IGridColors.Impl(
	/* Walls foreground */
	ImmutableList.of(Color.WHITE),
	/* Walls backgrounds */
	ImmutableList.of(new Color(43, 43, 43)),
	/* Empty cells foreground */
	ImmutableList.of(Color.WHITE),
	/* Empty cells backgrounds */
	ImmutableList.of(new Color(82, 82, 82)),
	/* Lit walls foreground */
	ImmutableList.of(Color.white, new Color(255, 245, 172), new Color(255, 224, 172),
			new Color(255, 207, 172)),
	/* Lighting */
	ImmutableList.of(computeLights(new Color(255, 247, 0)), computeLights(new Color(255, 217, 0)),
			computeLights(new Color(255, 133, 0))));
}
