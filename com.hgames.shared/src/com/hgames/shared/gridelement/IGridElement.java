package com.hgames.shared.gridelement;

import java.io.Serializable;

import com.hgames.shared.color.IColorProvider;
import com.hgames.shared.monster.IGuardableProvider;

import squidpony.squidmath.Coord;

/**
 * Something that is on the grid.
 * 
 * @author churlin
 */
public interface IGridElement extends IColorProvider, IGuardableProvider, Serializable {

	/**
	 * @return The x-coordinate.
	 */
	public int getX();

	/**
	 * @return The ordinate.
	 */
	public int getY();

	/**
	 * Sets {@code this}' coordinates.
	 * 
	 * @param x
	 * @param y
	 */
	public void setXY(int x, int y);

	/**
	 * @return {@code this}' coordinates.
	 */
	public Coord toCoord();

	/**
	 * @return Whether this element is controlled by a player.
	 */
	public boolean isPlayer();

	/**
	 * @return Whether this is a wall.
	 */
	public boolean isWall();

	public boolean canMove();

	public boolean hasHealth();

	/**
	 * @return This element's health.
	 * @throws IllegalStateException
	 *             If {@link #hasHealth()} does not hold.
	 */
	public int getHealth();

	/**
	 * @return The maximum health that {@code this} can have.
	 */
	public int getFullHealth();

	/**
	 * @return Whether {@code this} is dead.
	 */
	public boolean isDead();

	/**
	 * @return The symbol with which this element is drawn.
	 */
	public char getSymbol();

	public Kind getKind();

	/**
	 * @return The name of this element. It is the player's name if it is a
	 *         player, the monster's name otherwise.
	 */
	public String getName();

	/**
	 * @author Clément Hurlin
	 */
	public static enum Kind {
		ANIMATE, INANIMATE;
	}

	/**
	 * @author Clément Hurlin
	 */
	public static abstract class Skeleton implements IGridElement {

		private static final long serialVersionUID = 6096454429454670682L;

		@Override
		public final Coord toCoord() {
			return Coord.get(getX(), getY());
		}

		@Override
		public final boolean isDead() {
			return getHealth() <= 0;
		}

	}
}
