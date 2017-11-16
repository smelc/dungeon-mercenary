package com.hgames.core.item;

import com.hgames.core.level.Movable;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class ItemNCoord implements Movable {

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
	public boolean setCoord(Coord c) {
		return false;
	}

	@Override
	public boolean setX(int x) {
		return false;
	}

	@Override
	public boolean setY(int y) {
		return false;
	}

	@Override
	public boolean ensureCoord(int ensuredX, int ensuredY) {
		/* Because #coord cannot be set */
		return getX() == ensuredX && getY() == ensuredY;
	}

	@Override
	public MovableKind getMovableKind() {
		return MovableKind.ITEM;
	}

	@Override
	public String toString() {
		return item + " at " + coord.x + "," + coord.y;
	}

}
