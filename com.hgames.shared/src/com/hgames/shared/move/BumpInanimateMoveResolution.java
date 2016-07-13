package com.hgames.shared.move;

import com.hgames.shared.gridelement.IStackedGridElements;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class BumpInanimateMoveResolution implements IMoveResolution {

	/** The wall bumped into, if any. Can be {@code null}. */
	public final IStackedGridElements.Wall w;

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
	public BumpInanimateMoveResolution(IStackedGridElements.Wall w, /* @Nullable */String toShow,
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
