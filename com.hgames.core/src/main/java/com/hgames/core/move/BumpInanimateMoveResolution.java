package com.hgames.core.move;

import com.hgames.core.gridelement.IMapCell;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class BumpInanimateMoveResolution implements IMoveResolution {

	/** The wall bumped into, if should be considered. */
	public final /* @Nullable */ IMapCell.Wall w;

	public final Coord dest;

	/**
	 * @param w
	 *            The wall bumped into.
	 * @param dest
	 *            The destination of the move. It can be different from the
	 *            starting point, even if encountering a wall, after a dash.
	 */
	public BumpInanimateMoveResolution(/* @Nullable */ IMapCell.Wall w, Coord dest) {
		this.w = w;
		this.dest = dest;
	}

	@Override
	public final Kind getKind() {
		return Kind.BUMP_INANIMATE;
	}

}
