package com.hgames.core.dm.color;

import com.hgames.core.dm.grid.ILevelColors;

/**
 * A theme of colors. It is pretty standard: greyish walls and floors and light
 * walls foregrounds.
 * 
 * @author smelC
 */
public class GreyCastleGridColors extends ILevelColors.Builder {

	public GreyCastleGridColors() {
		/* Walls foreground */
		addWallFG(buildOpaque(255, 255, 255));
		/* Walls backgrounds */
		addWallBG(buildOpaque(43, 43, 43));
		/* Empty cells background */
		addFloorBG(buildOpaque(51, 51, 51));
		/* Background of closed doors */
		addClosedDoorBG(buildOpaque(66, 28, 28));
		addRedCarpetBG(buildOpaque(57, 33, 33));
		setDoorFG(buildOpaque(153, 102, 102));

		tombs = buildOpaque(206, 206, 206);
	}

}
