package com.hgames.core.dm.gridelement;

import squidpony.squidmath.Coord;

/**
 * Something that does something on an {@link IMapCell}.
 * 
 * @author smelC
 */
public interface IMapCellAffector {

	/**
	 * @param c
	 *            Where {@code mc} is.
	 * @param mc
	 */
	public void affect(Coord c, IMapCell mc);

}
