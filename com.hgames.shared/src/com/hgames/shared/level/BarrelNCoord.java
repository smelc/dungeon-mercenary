package com.hgames.shared.level;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class BarrelNCoord implements AddableToUncreatedLevel {

	public final BarrelKind bk;
	public final Coord c;

	private static final long serialVersionUID = -6078259688782857027L;

	public BarrelNCoord(BarrelKind bk, Coord c) {
		this.bk = bk;
		this.c = c;
	}

	@Override
	public final AddableToUncreatedLevelKind getAddableToUncreatedLevelKind() {
		return AddableToUncreatedLevelKind.BARREL;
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
	public Coord toCoord() {
		return c;
	}

	@Override
	public final String toString() {
		return bk + " at " + c.x + "," + c.y;
	}
}
