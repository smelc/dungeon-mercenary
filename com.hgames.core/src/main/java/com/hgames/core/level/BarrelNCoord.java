package com.hgames.core.level;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class BarrelNCoord implements Movable {

	public final BarrelKind bk;
	public final Coord c;

	private static final long serialVersionUID = -6078259688782857027L;

	public BarrelNCoord(BarrelKind bk, Coord c) {
		this.bk = bk;
		this.c = c;
	}

	@Override
	public final MovableKind getMovableKind() {
		return MovableKind.BARREL;
	}

	@Override
	public int getX() {
		return c.x;
	}

	@Override
	public int getY() {
		return c.y;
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
	public Coord toCoord() {
		return c;
	}

	@Override
	public boolean ensureCoord(int ensuredX, int ensuredY) {
		/* Because #c cannot be set */
		return getX() == ensuredX && getY() == ensuredY;
	}

	@Override
	public final String toString() {
		return bk + " at " + c.x + "," + c.y;
	}
}
