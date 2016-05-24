package com.hgames.shared.color;

import com.hgames.shared.grid.ILevelColors;

/**
 * A theme of colors. It is pretty standard: greyish walls and floors and light
 * walls foregrounds.
 * 
 * @author smelC
 */
public class GreyCastleGridColors extends ILevelColors.Builder {

	public static final int START_DEPTH = 1;
	public static final int END_DEPTH = 4;

	public GreyCastleGridColors() {
		/* Walls foreground */
		addWallFG(buildOpaque(255, 255, 255));
		/* Walls backgrounds */
		addWallBG(buildOpaque(43, 43, 43));
		/* Empty cells background */
		addEmpty(buildOpaque(51, 51, 51));
		/* Background of closed doors */
		addClosedDoorBG(buildOpaque(66, 28, 28));
		addRedCarpetBG(buildOpaque(57, 33, 33));

		tombs = buildOpaque(206, 206, 206);
	}

}
