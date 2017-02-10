package com.hgames.core.dm;

import com.hgames.core.dm.color.IColor;

/**
 * @author smelC
 */
public interface IShapeDrawer {

	/**
	 * @param x
	 * @param y
	 * @param size
	 * @param color
	 * @param mapRelative
	 *            Whether to interpret {@code (x, y)} as relative to the game's
	 *            map.
	 */
	public void drawPoint(float x, float y, int size, IColor color, boolean mapRelative);

	public void dispose();

}
