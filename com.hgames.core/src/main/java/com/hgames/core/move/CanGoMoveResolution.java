package com.hgames.core.move;

import java.util.List;

import com.hgames.core.ItemOrTrap;
import com.hgames.core.gridelement.floor.IDoor;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class CanGoMoveResolution implements IMoveResolution {

	/** The item at the destination (if any) */
	public final /* @Nullable */ ItemOrTrap iot;

	/** The door to unlock at the destination (if any) */
	public final /* @Nullable */ IDoor unlock;

	public final Coord dest;

	public final boolean dash;

	public final /* @Nullable */ List<Coord> pullOrPush;

	/**
	 * @param iot
	 *            The item to pick, or the trap to trigger.
	 * @param unlock
	 *            The door to unlock, if any
	 * @param dest
	 *            The destination of the move.
	 * @param dash
	 *            Whether it was a dash move.
	 */
	public CanGoMoveResolution(/* @Nullable */ ItemOrTrap iot, /* @Nullable */ IDoor unlock, Coord dest, boolean dash) {
		this(iot, unlock, dest, dash, null);
	}

	/**
	 * @param iot
	 *            The item to pick, or the trap to trigger.
	 * @param unlock
	 *            The door to unlock, if any
	 * @param dest
	 *            The destination of the move.
	 * @param dash
	 *            Whether it was a dash move.
	 * @param pullOrPush
	 *            Cells containing barrels that are pushed or pulled. Can be
	 *            {@code null}.
	 */
	public CanGoMoveResolution(/* @Nullable */ ItemOrTrap iot, /* @Nullable */ IDoor unlock, Coord dest, boolean dash,
			List<Coord> pullOrPush) {
		this.iot = iot;
		assert unlock == null || unlock.requiresKey();
		this.unlock = unlock;
		this.dest = dest;
		this.dash = dash;
		this.pullOrPush = pullOrPush;
	}

	@Override
	public final Kind getKind() {
		return Kind.CAN_GO;
	}

}
