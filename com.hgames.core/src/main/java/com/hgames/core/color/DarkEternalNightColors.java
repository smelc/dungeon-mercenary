package com.hgames.core.color;

import com.hgames.core.level.colors.ColorTheme;
import com.hgames.core.level.colors.LevelColorsBuilder;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;

/**
 * A freaking awesome theme of colors, that is very very black; as if lights
 * were turned off.
 * 
 * @author smelC
 */
public class DarkEternalNightColors extends LevelColorsBuilder {

	public DarkEternalNightColors() {
		super(ColorTheme.DARK_ETERNAL_NIGHT);

		final IColor black = buildOpaque(0, 0, 0);
		/* Walls foreground */
		addWallFG(black);
		/* Walls backgrounds */
		addWallBG(black);
		/* Empty cells background */
		addFloorBG(black);

		doorsFG = Colors.WHITE;
	}

}
