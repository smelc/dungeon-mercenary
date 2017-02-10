package com.hgames.core.dm.color;

import com.hgames.core.dm.grid.ILevelColors;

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
