package com.hgames.shared.gridelement;

import com.hgames.shared.Utils;
import com.hgames.shared.color.IBloodSpatterColorProvider;
import com.hgames.shared.color.IColorProvider;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.ILevelColors;

/**
 * An inanimate element i.e. an element that cannot move (for example a wall).
 * It may have health, even if it is a wall (walls can be destroyed!).
 * 
 * @author Clément Hurlin
 */
public interface IInanimateElement extends IGridElement {

	/**
	 * Sets {@code this} as an arch.
	 */
	public void setArch();

	/**
	 * Sets {@code this} as a stair.
	 * 
	 * @param upwards
	 */
	public void setStair(boolean upwards);

	/**
	 * @return The index of the color of this element, in the list returned by
	 *         {@link ILevelColors#getWalls(ILevelColors.Layer)} for the
	 *         foreground layer.
	 */
	public int getForegroundColor();

	/**
	 * Changes {@code this}'s foreground color. The given index refers is valid
	 * in the list returned by {@link ILevelColors#getWalls(ILevelColors.Layer)}
	 * for the foreground layer.
	 */
	public void setForegroundColor(int colorIdx);

	public void increaseBloodSpatter();

	public InanimateKind getInanimateKind();

	/**
	 * @author Clément Hurlin
	 */
	public static enum InanimateKind {
		ARCH, STAIR_UP, STAIR_DOWN, VANILLA;

		public boolean isArchOrStair() {
			switch(this) {
			case ARCH:
			case STAIR_DOWN:
			case STAIR_UP:
				return true;
			case VANILLA:
				return false;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

	/**
	 * @author Clément Hurlin
	 */
	public static class Impl extends IGridElement.Skeleton implements IInanimateElement {

		protected final String name;
		protected char sym;
		protected final int x;
		protected final int y;
		protected int fgColor;

		protected final boolean isWall;

		protected int bloodSpatter = 0;

		/**
		 * @param fgColor
		 *            The color of this element, in the list returned by
		 *            {@link ILevelColors#getWalls(ILevelColors.Layer)} for the
		 *            foreground layer.
		 */
		Impl(String name, char sym, int x, int y, boolean isWall, int fgColor) {
			this.name = name;
			this.sym = sym;
			this.x = x;
			this.y = y;
			if (fgColor < 0)
				throw new IllegalStateException("Index of color cannot be negative");
			this.fgColor = fgColor;
			this.isWall = isWall;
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
		public void setArch() {
			this.sym = Constants.ARCH;
		}

		@Override
		public void setStair(boolean upwards) {
			this.sym = upwards ? Constants.STAIR_UP : Constants.STAIR_DOWN;
		}

		@Override
		public InanimateKind getInanimateKind() {
			switch (sym) {
			case Constants.ARCH:
				return InanimateKind.ARCH;
			case Constants.STAIR_DOWN:
				return InanimateKind.STAIR_DOWN;
			case Constants.STAIR_UP:
				return InanimateKind.STAIR_UP;
			default:
				return InanimateKind.VANILLA;
			}
		}

		@Override
		public void setForegroundColor(int colorIdx) {
			fgColor = colorIdx;
		}

		@Override
		public void increaseBloodSpatter() {
			if (bloodSpatter < 10)
				bloodSpatter++;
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
		public int getFullHealth() {
			return Constants.INANIMATE_HEALTH;
		}

		@Override
		public char getSymbol() {
			return sym;
		}

		@Override
		public int getForegroundColor() {
			return fgColor;
		}

		@Override
		public IColorProvider.Kind getColorProviderKind() {
			return bloodSpatter == 0 ? IColorProvider.Kind.GRID_ELEMENT : IColorProvider.Kind.BLOOD_SPATTER;
		}

		@Override
		public Object toIColorProvider() {
			if (getColorProviderKind() == IColorProvider.Kind.GRID_ELEMENT)
				return this;
			else {
				assert 0 <= bloodSpatter && bloodSpatter <= 10;
				return IBloodSpatterColorProvider.Members.LEVELS[bloodSpatter];
			}
		}

		@Override
		public final IGridElement.Kind getKind() {
			return IGridElement.Kind.INANIMATE;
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
