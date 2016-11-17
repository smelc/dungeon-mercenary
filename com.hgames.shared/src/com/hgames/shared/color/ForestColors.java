package com.hgames.shared.color;

import com.hgames.shared.grid.ILevelColors;

/**
 * @author smelC
 */
public class ForestColors extends ILevelColors.Builder {

	public static final int STARTING_DEPTH = 10;
	public static final int END_DEPTH = 12;

	public ForestColors() {
		/* Walls foreground */
		// forest-trial-4
		addWallFG(buildOpaque(121, 145, 44));
		/* Walls backgrounds */
		addWallBG(buildOpaque(54, 58, 11));
		/* Empty cells background */
		addFloorBG(buildOpaque(110, 174, 25));

		// /* Walls foreground */
		// // forest-trial-2
		// addWallFG(buildOpaque(93, 82, 43));
		// /* Walls backgrounds */
		// addWallBG(buildOpaque(54, 58, 11));
		// /* Empty cells background */
		// addEmpty(buildOpaque(115, 126, 20));

		// forest-trial-1
		/* Walls foreground */
		// addWallFG(buildOpaque(100, 104, 15));
		// /* Walls backgrounds */
		// addWallBG(buildOpaque(54, 58, 11));
		// /* Empty cells background */
		// addEmpty(buildOpaque(115, 126, 20));

		// /* Walls foreground */
		// addWallFG(buildOpaque(175, 199, 174));
		// /* Walls backgrounds */
		// addWallBG(buildOpaque(88, 42, 42));
		// addWallBG(buildOpaque(92, 48, 48));
		// addWallBG(buildOpaque(96, 54, 54));
		// /* Empty cells background */
		// addEmpty(buildOpaque(90, 134, 93));

		/* Background of closed doors */
		addClosedDoorBG(buildOpaque(72, 52, 30));

		addRedCarpetBG(buildOpaque(159, 126, 76));

		// grasses.clear();
		// grasses.add(buildOpaque(205, 191, 37));
		// grasses.add(buildOpaque(183, 160, 36));
		// grasses.add(buildOpaque(145, 134, 15));

		deepWatersBG.clear();
		deepWatersBG.add(new IColor.Impl(53, 142, 198));
		deepWatersBG.add(new IColor.Impl(76, 140, 181));
		deepWatersBG.add(new IColor.Impl(81, 131, 163));

		deepWatersFG.clear();
		deepWatersFG.addAll(deepWatersBG);

		torches = buildOpaque(220, 121, 0);
	}

}
