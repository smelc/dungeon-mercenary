package com.hgames.shared.move;

import com.hgames.shared.gridelement.wall.ItemOnRack;

/**
 * @author smelC
 */
public final class BumpInanimateFilledRackMoveResolution implements IMoveResolution {

	public final ItemOnRack wall;

	/**
	 * @param wall
	 *            The wall containing the item.
	 */
	public BumpInanimateFilledRackMoveResolution(ItemOnRack wall) {
		if (wall == null)
			throw new NullPointerException();
		this.wall = wall;
	}

	@Override
	public final IMoveResolution.Kind getKind() {
		return IMoveResolution.Kind.BUMP_INANIMATE_FILLED_RACK;
	}
}
