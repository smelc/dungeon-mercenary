package com.hgames.shared.move;

import com.hgames.shared.ItemOrTrap;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class CanGoMoveResolution implements IMoveResolution {

	/** The item at the destination (if any) */
	public final /* @Nullable */ ItemOrTrap iot;

	public final Coord dest;

	/**
	 * @param iot
	 *            The item to pick, or the trap to trigger.
	 * @param dest
	 *            The destination of the move.
	 */
	public CanGoMoveResolution(/* /*@Nullable */ ItemOrTrap iot, Coord dest) {
		this.iot = iot;
		this.dest = dest;
	}

	@Override
	public final Kind getKind() {
		return Kind.CAN_GO;
	}

}
