package com.hgames.shared.color;

import com.hgames.shared.grid.ILevelColors;

/**
 * A theme of colors.
 * 
 * @author Clément Hurlin
 */
public class GreyCastleGridColors extends ILevelColors.Builder {

	public GreyCastleGridColors() {
		/* Walls foreground */
		addWallFG(buildOpaque(255, 255, 255));
		/* Walls backgrounds */
		addWallBG(buildOpaque(43, 43, 43));
		/* Empty cells background */
		addEmpty(buildOpaque(51, 51, 51));
		/* Lighting */
		addLighting(computeLights(buildOpaque(255, 247, 0)));
		addLighting(computeLights(buildOpaque(255, 217, 0)));
		addLighting(computeLights(buildOpaque(255, 133, 0)));
	}

	// public static final IGridColors COPPER_THEME = new IGridColors.Impl(
	// /* Walls foreground */
	// ImmutableList.of(Color.WHITE),
	// /* Walls backgrounds */
	// ImmutableList.of(new Color(103, 20, 20), new Color(92, 28, 28), new
	// Color(74, 37, 37), new Color(84, 18,
	// 18)),
	// /* Empty cells foreground */
	// ImmutableList.of(Color.WHITE, new Color(218, 216, 214), new Color(231,
	// 229, 226),
	// new Color(240, 240, 240)),
	// /* Empty cells backgrounds */
	// ImmutableList.of(new Color(37, 25, 0), new Color(45, 28, 1), new
	// Color(50, 29, 2), new Color(56, 32, 3)),
	// /* Lit walls foreground */
	// ImmutableList.of(Color.white, new Color(255, 197, 152), new Color(255,
	// 181, 62), new Color(248, 152, 51),
	// new Color(255, 245, 100)),
	// /* Lighting */
	// ImmutableList.of(computeLights(new Color(255, 247, 0)), computeLights(new
	// Color(255, 217, 0)),
	// computeLights(new Color(255, 133, 0))));
}
