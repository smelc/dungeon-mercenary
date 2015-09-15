package com.hgames.shared.gridelement;

import java.awt.Color;

import com.hgames.shared.grid.Constants;

/**
 * An inanimate element i.e. an element that cannot move (for example a wall).
 * It may have health, even if it is a wall (walls can be destroyed!).
 * 
 * @author Clément Hurlin
 */
public interface IInanimateElement extends IGridElement {

	/**
	 * @return A clone of {@code this} whose symbol is {@link Constants#ARCH}.
	 */
	public IInanimateElement setArch();

	/**
	 * @param c
	 * @return A clone of {@code this} (or {@code this} itself if unaffected)
	 *         whose foreground color has been changed.
	 */
	public IInanimateElement setForegroundColor(Color c);

	/**
	 * @author Clément Hurlin
	 */
	public static class Impl extends IGridElement.Skeleton implements IInanimateElement {

		protected final String name;
		protected char sym;
		protected final int x;
		protected final int y;
		protected Color fgColor;

		protected final boolean isWall;

		Impl(String name, char sym, int x, int y, Color fgColor, boolean isWall) {
			this.name = name;
			this.sym = sym;
			this.x = x;
			this.y = y;
			this.fgColor = fgColor;
			this.isWall = isWall;
		}

		@Override
		public IInanimateElement setArch() {
			return new Impl(name, Constants.ARCH, x, y, fgColor, isWall);
		}

		@Override
		public IInanimateElement setForegroundColor(Color c) {
			if (c == fgColor)
				return this;
			else
				return new Impl(name, sym, x, y, c, isWall);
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
		public boolean isWall() {
			return isWall;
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
		public Color getForegroundColor() {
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
