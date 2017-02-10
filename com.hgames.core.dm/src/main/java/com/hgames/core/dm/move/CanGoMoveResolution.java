package com.hgames.core.dm.move;

import java.util.List;

import com.hgames.core.dm.ItemOrTrap;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class CanGoMoveResolution implements IMoveResolution {

	/** The item at the destination (if any) */
	public final /* @Nullable */ ItemOrTrap iot;

	public final Coord dest;

	public final boolean dash;

	public final /* @Nullable */ List<Coord> pullOrPush;

	/**
	 * @param iot
	 *            The item to pick, or the trap to trigger.
	 * @param dest
	 *            The destination of the move.
	 * @param dash
	 *            Whether it was a dash move.
	 */
	public CanGoMoveResolution(/* /*@Nullable */ ItemOrTrap iot, Coord dest, boolean dash) {
		this(iot, dest, dash, null);
	}

	/**
	 * @param iot
	 *            The item to pick, or the trap to trigger.
	 * @param dest
	 *            The destination of the move.
	 * @param dash
	 *            Whether it was a dash move.
	 * @param pullOrPush
	 *            Cells containing barrels that are pushed or pulled. Can be
	 *            {@code null}.
	 */
	public CanGoMoveResolution(/* /*@Nullable */ ItemOrTrap iot, Coord dest, boolean dash,
			List<Coord> pullOrPush) {
		this.iot = iot;
		this.dest = dest;
		this.dash = dash;
		this.pullOrPush = pullOrPush;
	}

	@Override
	public final Kind getKind() {
		return Kind.CAN_GO;
	}

}
