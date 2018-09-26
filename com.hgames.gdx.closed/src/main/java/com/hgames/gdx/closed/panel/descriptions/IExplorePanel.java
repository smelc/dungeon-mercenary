package com.hgames.gdx.closed.panel.descriptions;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface IExplorePanel {

	/** @return Whether this panel must be closed if the player hovers over a different place */
	public boolean closeUponExploreCoordChange();

	/** @return The coordinate of the stuff being described */
	public Coord getExplored();

}
