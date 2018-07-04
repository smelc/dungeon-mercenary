package com.hgames.core.messages;

import com.hgames.rhogue.grid.Positioned;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class PositionedColoredString<T> implements Positioned {

	protected final T color;
	protected final String text;
	protected final Coord where;

	public PositionedColoredString(Coord where, String text, T color) {
		this.where = where;
		this.text = text;
		this.color = color;
	}

	@Override
	public boolean ensureCoord(int x, int y) {
		return where.x == x && where.y == y;
	}

	@Override
	public int getX() {
		return where.x;
	}

	@Override
	public int getY() {
		return where.y;
	}

	@Override
	public boolean setX(int x) {
		return false;
	}

	@Override
	public boolean setY(int y) {
		return false;
	}

}
