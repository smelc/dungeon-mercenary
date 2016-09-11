package com.hgames.shared.move;

import com.hgames.shared.gridelement.IMapCell;

/**
 * @author smelC
 */
public final class BumpInanimateFilledRackMoveResolution implements IMoveResolution {

	public final IMapCell.Wall wall;

	/**
	 * @param wall
	 *            The wall containing the item.
	 */
	public BumpInanimateFilledRackMoveResolution(IMapCell.Wall wall) {
		if (wall == null)
			throw new NullPointerException();
		assert wall.hasItemOnRack();
		this.wall = wall;
	}

	@Override
	public final IMoveResolution.Kind getKind() {
		return IMoveResolution.Kind.BUMP_INANIMATE_FILLED_RACK;
	}
}
