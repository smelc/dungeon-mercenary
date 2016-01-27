package com.hgames.shared.grid;

import java.io.Serializable;

import com.hgames.shared.gridelement.IStackedGridElements;

/**
 * The configuration of a grid. It describes what the symbols mean in grids,
 * i.e. {@code char[][]} arrays. This type is used when initializing grids,
 * afterwards {@link IStackedGridElements} takes control.
 * 
 * @author smelC
 */
public interface IGridConfiguration extends Serializable {

	public boolean isDoor(char c);

	/**
	 * @param c
	 * @return If 'c' is an empty location, i.e. a plain one where players and
	 *         monsters can go.
	 */
	public boolean isEmpty(char c);

	public boolean isWall(char c);

	public boolean isGrass(char c);

	public boolean isShallowWater(char c);

	public boolean isTrap(char c);

	public boolean isWater(char c);

	public boolean isPerlinSensitive(char c);

	public char getDoor();

	/**
	 * @return Characters that depict an empty walkable cell.
	 */
	public char getEmpty();

	public char getGrass();

	public char getWall();

	public char getWater();

	public char getShallowWater();

	public double getDefaultLightResistance();

	public RawMapSymbol interpret(char c);

	/**
	 * @author smelC
	 */
	public static enum RawMapSymbol {
		/*
		 * If this enum is extended, so should the implementation of 'interpret'
		 */
		EMPTY, DOOR, GRASS, SHALLOW_WATER, WALL, WATER;
	}

	public static final IGridConfiguration DEFAULT_CONFIG = new DefaultGridConfiguration();

	/**
	 * @author smelC
	 */
	static class DefaultGridConfiguration implements IGridConfiguration {

		private static final long serialVersionUID = 5013969701111367160L;

		@Override
		public boolean isDoor(char c) {
			return c == getDoor();
		}

		@Override
		public boolean isEmpty(char c) {
			return c == getEmpty();
		}

		@Override
		public boolean isWall(char c) {
			return c == getWall();
		}

		@Override
		public boolean isGrass(char c) {
			return c == getGrass();
		}

		@Override
		public boolean isShallowWater(char c) {
			return c == getShallowWater();
		}

		@Override
		public boolean isWater(char c) {
			/* Squidlib's convention */
			return c == getWater();
		}

		@Override
		public boolean isPerlinSensitive(char c) {
			return isWater(c) || isShallowWater(c);
		}

		@Override
		public boolean isTrap(char c) {
			/* Squidlib's convention */
			return Constants.TRAP == c;
		}

		@Override
		public char getDoor() {
			return Constants.DOOR;
		}

		@Override
		public char getEmpty() {
			/* SquidLib's convention */
			return Constants.DOT;
		}

		@Override
		public char getGrass() {
			return Constants.GRASS;
		}

		@Override
		public char getWall() {
			/* SquidLib's convention */
			return Constants.WALL;
		}

		@Override
		public char getWater() {
			/* SquidLib's convention */
			return Constants.WATER;
		}

		@Override
		public char getShallowWater() {
			/* SquidLib's convention */
			return Constants.SHALLOW_WATER;
		}

		@Override
		public RawMapSymbol interpret(char c) {
			if (isEmpty(c))
				return RawMapSymbol.EMPTY;
			else if (isDoor(c) || Constants.SQUIDLIB_ADDITIONAL_DOOR == c)
				return RawMapSymbol.DOOR;
			else if (isGrass(c))
				return RawMapSymbol.GRASS;
			else if (isShallowWater(c))
				return RawMapSymbol.SHALLOW_WATER;
			else if (isWall(c))
				return RawMapSymbol.WALL;
			else if (isWater(c))
				return RawMapSymbol.WATER;
			else
				return null;
		}

		@Override
		public double getDefaultLightResistance() {
			return 0.25;
		}
	}
}
