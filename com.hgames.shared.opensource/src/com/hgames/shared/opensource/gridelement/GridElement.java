package com.hgames.shared.opensource.gridelement;

import static java.lang.String.format;
import squidpony.SColor;

/**
 * The basic implementation of {@link IGridElement}.
 * 
 * @author Clément Hurlin
 */
class GridElement implements IGridElement {

	protected String name;

	protected final char symbol;

	protected int x;
	protected int y;

	protected final boolean isPlayer;

	protected boolean canMove;

	protected boolean hasHealth;

	protected int health;

	/**
	 * Not {@code final}, because players can change their color.
	 */
	protected SColor fgColor;

	/**
	 * A new grid element.
	 */
	GridElement(String name, char symbol, boolean isPlayer, int x, int y, boolean canMove, boolean hasHealth,
			int health, SColor fgColor) {
		this.name = name;
		this.symbol = symbol;
		this.isPlayer = isPlayer;
		this.x = x;
		this.y = y;
		this.canMove = canMove;
		this.hasHealth = hasHealth;
		this.health = health;
		if (fgColor == null)
			throw new NullPointerException(format("Every %s must have a foreground color", getClass()
					.getSimpleName()));
		this.fgColor = fgColor;

		/* A player can move and has health. */
		assert !isPlayer() || (canMove() && hasHealth());
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public int getX() {
		return x;
	}

	@Override
	public int getY() {
		return y;
	}

	@Override
	public void setXY(int x, int y) {
		if (!canMove())
			throw new IllegalStateException("This element cannot move");
		this.x = x;
		this.y = y;
	}

	@Override
	public boolean isPlayer() {
		return isPlayer;
	}

	@Override
	public boolean canMove() {
		return canMove;
	}

	@Override
	public boolean hasHealth() {
		return hasHealth;
	}

	@Override
	public int getHealth() {
		if (hasHealth())
			return health;
		else
			throw new IllegalStateException("This grid element has no health");
	}

	@Override
	public char getSymbol() {
		return symbol;
	}

	@Override
	public SColor getForegroundColor() {
		return fgColor;
	}

	@Override
	public String toString() {
		return String.format("%s (%c) at (%d,%d)%s", name, symbol, x, y,
				hasHealth ? format(" (%d health)", health) : "");
	}

}
