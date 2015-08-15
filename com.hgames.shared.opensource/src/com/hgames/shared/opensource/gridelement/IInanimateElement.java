package com.hgames.shared.opensource.gridelement;

import com.hgames.shared.opensource.grid.Constants;

import squidpony.SColor;

/**
 * An inanimate element i.e. an element that cannot move (for example a wall).
 * It may have health, even if it is a wall (walls can be destructed!).
 * 
 * @author Clément Hurlin
 */
public interface IInanimateElement extends IGridElement {

	/**
	 * @author Clément Hurlin
	 */
	public static class Impl implements IInanimateElement {

		protected final String name;
		protected final char sym;
		protected final int x;
		protected final int y;
		protected SColor fgColor;

		Impl(String name, char sym, int x, int y, SColor fgColor) {
			this.name = name;
			this.sym = sym;
			this.x = x;
			this.y = y;
			this.fgColor = fgColor;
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
		public final void setXY(int x, int y) {
			throw new IllegalStateException("Cannot change the location of an inanimate element");
		}

		@Override
		public final boolean isPlayer() {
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
			return Constants.INANIMATE_HEALTH;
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
		public final Kind getKind() {
			return Kind.INANIMATE;
		}

		@Override
		public String getName() {
			return name;
		}

		@Override
		public String toString() {
			return String.format("%s (%c) at (%d,%d)", name, sym, x, y);
		}

	}

}
