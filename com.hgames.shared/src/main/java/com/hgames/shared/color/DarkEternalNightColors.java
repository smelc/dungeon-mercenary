package com.hgames.shared.color;

import com.hgames.shared.grid.ILevelColors;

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

		doorsFG = IColor.Impl.WHITE;
	}

}
