package com.hgames.core.gridelement;

import squidpony.squidmath.Coord;

/**
 * Something that does something on an {@link IMapCell}.
 * 
 * @author smelC
 */
public interface IMapCellAffector {

	/**
	 * @param c
	 *            Where {@code mc} is. Can be null, but should not happen.
	 * @param mc
	 *            Can be null, but should not happen.
	 */
	public void affect(/* @Nullable */ Coord c, /* @Nullable */ IMapCell mc, boolean dry);

	/**
	 * @return Whether the last call to {@link #affect(Coord, IMapCell, boolean)}
	 *         MUST be ran while the input and the scheduling is locked.
	 */
	public boolean requiresRealtime();

}
