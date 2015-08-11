package com.hgames.shared.opensource.gridelement;

/**
 * The basic implementation of {@link IGridElement}.
 * 
 * @author Clément Hurlin
 */
class GridElement implements IGridElement {

	protected String name;

	protected int x;
	protected int y;

	protected boolean canMove;

	protected boolean hasHealth;

	protected int health;

	/**
	 * A new grid element.
	 * 
	 * @param name
	 * @param x
	 * @param y
	 * @param canMove
	 * @param hasHealth
	 * @param health
	 */
	GridElement(String name, int x, int y, boolean canMove, boolean hasHealth, int health) {
		this.name = name;
		this.x = x;
		this.y = y;
		this.canMove = canMove;
		this.hasHealth = hasHealth;
		this.health = health;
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

}
