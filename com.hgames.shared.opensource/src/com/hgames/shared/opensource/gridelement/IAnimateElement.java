package com.hgames.shared.opensource.gridelement;

import squidpony.SColor;

import com.hgames.shared.opensource.team.ITeam;

/**
 * An animate element, i.e. an element that can move.
 * 
 * @author Clément Hurlin
 */
public interface IAnimateElement extends IGridElement {

	/**
	 * @return This element's team.
	 */
	public ITeam getTeam();

	/**
	 * @return The distance to which this element sees.
	 */
	public double getSightDistance();

	/**
	 * @author Clément Hurlin
	 */
	public static class Impl implements IAnimateElement {

		protected String name;
		protected char sym;

		protected int x;
		protected int y;

		protected int health;
		protected SColor fgColor;

		protected ITeam team;

		protected final boolean isPlayer;

		protected final double sightDistance;

		Impl(String name, char sym, int x, int y, int health, SColor fgColor, boolean isPlayer, ITeam team,
				double sightDistance) {
			this.name = name;
			if (x < 0)
				throw new IllegalStateException(String.format(
						"Creating an element with a negative coordinate (x:%d)", x));
			this.x = x;
			if (y < 0)
				throw new IllegalStateException(String.format(
						"Creating an element with a negative coordinate (y:%d)", y));
			this.y = y;
			this.health = health;
			this.sym = sym;
			this.fgColor = fgColor;
			this.team = team;
			this.isPlayer = isPlayer;
			this.sightDistance = sightDistance;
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
			this.x = x;
			this.y = y;
		}

		@Override
		public boolean isPlayer() {
			return isPlayer;
		}

		@Override
		public final boolean isWall() {
			return false;
		}

		@Override
		public boolean canMove() {
			return true;
		}

		@Override
		public boolean hasHealth() {
			return true;
		}

		@Override
		public int getHealth() {
			return health;
		}

		@Override
		public char getSymbol() {
			return sym;
		}

		@Override
		public SColor getForegroundColor() {
			return fgColor;
		}

		@Override
		public ITeam getTeam() {
			return team;
		}

		@Override
		public double getSightDistance() {
			return sightDistance;
		}

		@Override
		public Kind getKind() {
			return Kind.ANIMATE;
		}

		@Override
		public String getName() {
			return name;
		}

		@Override
		public String toString() {
			return String.format("%s (%c) at (%d,%d) with %d health (%s)", name, sym, x, y, health, team);
		}

	}

}
