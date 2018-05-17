package com.hgames.core.color;

import com.hgames.core.level.colors.ColorTheme;
import com.hgames.core.level.colors.LevelColorsBuilder;
import com.hgames.lib.color.ImmutableIColor;

/**
 * @author smelC
 */
public class ForestColors extends LevelColorsBuilder {

	public static final int STARTING_DEPTH = 10;
	public static final int END_DEPTH = 12;

	public ForestColors() {
		super(ColorTheme.FOREST);

		// /* Walls foreground */
		addWallFG(buildOpaque(93, 82, 43));
		/* Walls backgrounds */
		addWallBG(buildOpaque(54, 58, 11));
		/* Empty cells background */
		addFloorBG(buildOpaque(115, 126, 20));

		/* Background of closed doors */
		addClosedDoorBG(buildOpaque(224, 83, 30));

		addRedCarpetBG(buildOpaque(159, 126, 76));

		setDoorFG(buildOpaque(58, 210, 58));

		deepWatersBG.clear();
		deepWatersBG.add(new ImmutableIColor(53, 142, 198));
		deepWatersBG.add(new ImmutableIColor(76, 140, 181));
		deepWatersBG.add(new ImmutableIColor(81, 131, 163));

		deepWatersFG.clear();
		deepWatersFG.addAll(deepWatersBG);

		torches = buildOpaque(220, 121, 0);
	}

}
