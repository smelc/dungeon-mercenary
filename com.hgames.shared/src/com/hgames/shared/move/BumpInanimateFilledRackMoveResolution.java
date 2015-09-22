package com.hgames.shared.move;

import com.hgames.shared.gridelement.IStackedGridElements;

/**
 * @author Clément Hurlin
 */
public class BumpInanimateFilledRackMoveResolution implements IMoveResolution {

	public final IStackedGridElements.Wall wall;

	/**
	 * @param wall
	 *            The wall containing the item.
	 */
	public BumpInanimateFilledRackMoveResolution(IStackedGridElements.Wall wall) {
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
