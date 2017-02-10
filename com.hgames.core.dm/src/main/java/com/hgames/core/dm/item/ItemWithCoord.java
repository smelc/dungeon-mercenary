package com.hgames.core.dm.item;

import com.hgames.core.dm.InRightPartElement;
import com.hgames.core.dm.TAndCoord;

import squidpony.squidmath.Coord;

/**
 * A dumb pair.
 * 
 * @author smelC
 */
// FIXME CH Replace me by ItemNCoord
public class ItemWithCoord extends TAndCoord<Item> implements InRightPartElement {

	public ItemWithCoord(Item item, Coord coord) {
		super(item, coord);
	}

	@Override
	public final RightPartKind getRightPartKind() {
		return RightPartKind.ITEM_ON_RACK;
	}

}
