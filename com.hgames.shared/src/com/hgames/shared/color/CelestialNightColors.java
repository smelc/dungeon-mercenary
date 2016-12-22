package com.hgames.shared.color;

import com.hgames.shared.grid.ILevelColors;

/**
 * @author smelC
 */
public class CelestialNightColors extends ILevelColors.Builder {

	public CelestialNightColors() {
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
