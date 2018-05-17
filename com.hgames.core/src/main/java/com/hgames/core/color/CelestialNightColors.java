package com.hgames.core.color;

import com.hgames.core.level.colors.ColorTheme;
import com.hgames.core.level.colors.LevelColorsBuilder;

/**
 * @author smelC
 */
public class CelestialNightColors extends LevelColorsBuilder {

	public CelestialNightColors() {
		super(ColorTheme.CELESTIAL_NIGHT);

		/* Walls foreground */
		addWallFG(buildOpaque(220, 220, 255));
		/* Walls backgrounds */
		addWallBG(buildOpaque(0, 0, 33));
		/* Empty cells background */
		addFloorBG(buildOpaque(21, 21, 31));
		/* Background of closed doors */
		addClosedDoorBG(buildOpaque(28, 28, 66));
	}

}
