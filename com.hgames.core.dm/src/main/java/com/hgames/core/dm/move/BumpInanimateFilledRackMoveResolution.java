package com.hgames.core.dm.move;

import com.hgames.core.dm.gridelement.wall.ItemOnWall;

/**
 * @author smelC
 */
public final class BumpInanimateFilledRackMoveResolution implements IMoveResolution {

	public final ItemOnWall wall;

	/**
	 * @param wall
	 *            The wall containing the item.
	 */
	public BumpInanimateFilledRackMoveResolution(ItemOnWall wall) {
		if (wall == null)
			throw new NullPointerException();
		this.wall = wall;
	}

	@Override
	public final IMoveResolution.Kind getKind() {
		return IMoveResolution.Kind.BUMP_INANIMATE_FILLED_RACK;
	}
}
