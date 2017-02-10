package com.hgames.core.dm.move;

import com.hgames.core.dm.gridelement.IMapCell;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class BumpInanimateMoveResolution implements IMoveResolution {

	/** The wall bumped into, if should be considered. */
	public final /* @Nullable */ IMapCell.Wall w;

	/** The {@link String} to display to the user. */
	public final/* @Nullable */String message;

	public final Coord dest;

	/**
	 * @param w
	 *            The wall bumped into.
	 * @param toShow
	 *            The {@link String} to display to the user.
	 * @param dest
	 *            The destination of the move. It can be different from the
	 *            starting point, even if encountering a wall, after a dash.
	 */
	public BumpInanimateMoveResolution(/* @Nullable */ IMapCell.Wall w, /* @Nullable */String toShow,
			Coord dest) {
		this.w = w;
		this.message = toShow;
		this.dest = dest;
	}

	@Override
	public final Kind getKind() {
		return Kind.BUMP_INANIMATE;
	}

}
