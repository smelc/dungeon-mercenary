package com.hgames.shared.item;

import com.hgames.shared.level.AddableToUncreatedLevel;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class ItemNCoord implements AddableToUncreatedLevel {

	public final Item item;
	/** Where {@link #item} is */
	public final Coord coord;

	private static final long serialVersionUID = 3451762956113893371L;

	public ItemNCoord(Item item, Coord coord) {
		this.item = item;
		this.coord = coord;
	}

	@Override
	public int getX() {
		return coord.x;
	}

	@Override
	public int getY() {
		return coord.y;
	}

	@Override
	public Coord toCoord() {
		return coord;
	}

	@Override
	public AddableToUncreatedLevelKind getAddableToUncreatedLevelKind() {
		return AddableToUncreatedLevelKind.ITEM;
	}

	@Override
	public String toString() {
		return item + " at " + coord.x + "," + coord.y;
	}

}
