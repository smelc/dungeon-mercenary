package com.hgames.shared.item;

import com.hgames.shared.InRightPartElement;

import squidpony.squidmath.Coord;

/**
 * A dumb pair.
 * 
 * @author smelC
 */
public class ItemWithCoord implements InRightPartElement {

	public final Item item;
	public final Coord coord;

	public ItemWithCoord(Item item, Coord coord) {
		this.item = item;
		this.coord = coord;
	}

	@Override
	public final RightPartKind getRightPartKind() {
		return RightPartKind.ITEM_WITH_COORD;
	}

}
