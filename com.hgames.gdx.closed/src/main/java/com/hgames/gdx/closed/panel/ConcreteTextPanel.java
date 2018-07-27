package com.hgames.gdx.closed.panel;

import com.hgames.core.SizeManager;

/**
 * Was the subtype of {@link HTextPanel} that I should always use.
 * 
 * @author smelC
 */
@Deprecated
public class ConcreteTextPanel {

	protected static final float BIG_RATIO = 0.9f;
	protected static final float SMALL_RATIO = 0.66f;

	public static float desiredWidth(SizeManager szm) {
		final float mapMaxWidth = szm.mapMaximumVisibleHorizontalPixels;
		final float widthMult = szm.wide ? SMALL_RATIO : BIG_RATIO;
		return mapMaxWidth * widthMult;
	}

	public static float desiredMaxHeight(final SizeManager szm) {
		final float mapHeight = szm.mapMaximumVisibleVerticalPixels;
		final float heightMult = szm.wide ? BIG_RATIO : SMALL_RATIO;
		final float maxHeight = mapHeight * heightMult;
		return maxHeight;
	}
}
