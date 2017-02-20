package com.hgames.core.dm.color;

import com.hgames.core.dm.grid.ILevelColors;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;

/**
 * A freaking awesome theme of colors, that is very very black; as if lights
 * were turned off.
 * 
 * @author smelC
 */
public class DarkEternalNightColors extends ILevelColors.Builder {

	public DarkEternalNightColors() {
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
