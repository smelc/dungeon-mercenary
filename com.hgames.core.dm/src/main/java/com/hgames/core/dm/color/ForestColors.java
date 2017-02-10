package com.hgames.core.dm.color;

import com.hgames.core.dm.grid.ILevelColors;

/**
 * @author smelC
 */
public class ForestColors extends ILevelColors.Builder {

	public static final int STARTING_DEPTH = 10;
	public static final int END_DEPTH = 12;

	public ForestColors() {
		// /* Walls foreground */
		addWallFG(buildOpaque(93, 82, 43));
		/* Walls backgrounds */
		addWallBG(buildOpaque(54, 58, 11));
		/* Empty cells background */
		addFloorBG(buildOpaque(115, 126, 20));

		/* Background of closed doors */
		addClosedDoorBG(buildOpaque(72, 52, 30));

		addRedCarpetBG(buildOpaque(159, 126, 76));

		deepWatersBG.clear();
		deepWatersBG.add(new IColor.Impl(53, 142, 198));
		deepWatersBG.add(new IColor.Impl(76, 140, 181));
		deepWatersBG.add(new IColor.Impl(81, 131, 163));

		deepWatersFG.clear();
		deepWatersFG.addAll(deepWatersBG);

		torches = buildOpaque(220, 121, 0);
	}

}
