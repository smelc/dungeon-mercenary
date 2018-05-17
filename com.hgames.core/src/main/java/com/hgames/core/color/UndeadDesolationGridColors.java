package com.hgames.core.color;

import com.hgames.core.level.colors.ColorTheme;
import com.hgames.core.level.colors.LevelColorsBuilder;

/**
 * A theme of colors. It is "ice"-like i.e. walls backgrounds and floors are
 * mostly white; and walls foregrounds are light blue.
 * 
 * @author smelC
 * 
 * @see GreyCastleGridColors
 */
public class UndeadDesolationGridColors extends LevelColorsBuilder {

	public static final int STARTING_DEPTH = 5;
	public static final int END_DEPTH = 7;

	public UndeadDesolationGridColors() {
		super(ColorTheme.UNDEAD_DESOLATIONS);

		/* Walls foreground */
		addWallFG(buildOpaque(192, 255, 250));
		/* Walls backgrounds */
		addWallBG(buildOpaque(143, 143, 143));
		/* Empty cells background */
		addFloorBG(buildOpaque(151, 151, 151));
		addClosedDoorBG(buildOpaque(95, 91, 210));
		/* Red carpet */
		addRedCarpetBG(buildOpaque(162, 254, 255));
		setDoorFG(buildOpaque(54, 210, 210));
	}

}
