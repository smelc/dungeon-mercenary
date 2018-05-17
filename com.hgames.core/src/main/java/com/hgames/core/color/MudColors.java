package com.hgames.core.color;

import com.hgames.core.level.colors.ColorTheme;
import com.hgames.core.level.colors.LevelColorsBuilder;

/**
 * @author smelC
 */
public class MudColors extends LevelColorsBuilder {

	public static final int START_DEPTH = 8;
	public static final int END_DEPTH = 9;

	public MudColors() {
		super(ColorTheme.MUD);

		/* Walls foreground */
		addWallFG(buildOpaque(199, 176, 174));
		/* Walls backgrounds */
		addWallBG(buildOpaque(96, 47, 43));
		/* Empty cells background */
		addFloorBG(buildOpaque(139, 94, 90));
		/* Background of closed doors */
		addClosedDoorBG(buildOpaque(240, 149, 0));

		addRedCarpetBG(buildOpaque(159, 126, 76));

		setDoorFG(buildOpaque(160, 48, 39));

		grasses.clear();
		grasses.add(buildOpaque(205, 191, 37));
		grasses.add(buildOpaque(183, 160, 36));
		grasses.add(buildOpaque(145, 134, 15));

		deepWatersBG.clear();
		deepWatersBG.add(buildOpaque(112, 255, 251));
		deepWatersBG.add(buildOpaque(52, 220, 215));
		deepWatersBG.add(buildOpaque(67, 253, 248));
		deepWatersBG.add(buildOpaque(107, 212, 210));

		deepWatersFG.clear();
		deepWatersFG.add(buildOpaque(112, 255, 255));
		deepWatersFG.add(buildOpaque(52, 220, 255));
		deepWatersFG.add(buildOpaque(67, 253, 255));
		deepWatersFG.add(buildOpaque(107, 212, 255));

		torches = buildOpaque(220, 121, 0);
	}

	@Override
	protected int getShallowWaterLighter() {
		return super.getShallowWaterLighter() / 3;
	}
}
