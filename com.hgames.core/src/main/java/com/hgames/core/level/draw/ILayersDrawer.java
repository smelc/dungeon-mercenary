package com.hgames.core.level.draw;

import com.hgames.core.game.Game;
import com.hgames.core.grid.DrawOptions;
import com.hgames.core.level.Level;

/**
 * @author smelC
 * 
 * @param <T>
 *            The type of colors
 */
public interface ILayersDrawer<T> {

	/** @return Whether it could be honored */
	public boolean draw(Game<?, T> game, DrawOptions opts, double perlinCounter);

	/**
	 * Method to call to erase colors computed before, that become erroneous when a
	 * filter becomes applied globally.
	 */
	public void handleColorCenterChange();

	/** Method called before {@link #draw} */
	public void setLevelAndViewport(Level<?, T> level, int horizontalVisibleCells, int verticalVisibleCells);

}
