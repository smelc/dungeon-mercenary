package com.hgames.shared.grid;

import java.io.Serializable;

import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IMapCell;

/**
 * The configuration of a grid. It describes what the symbols mean in grids,
 * i.e. {@code char[][]} arrays. This type is used when initializing grids,
 * afterwards {@link IMapCell} takes control.
 * 
 * @author smelC
 */
public interface IGridConfiguration extends Serializable {

	public boolean isChasm(char c);

	public boolean isDoor(char c);

	/**
	 * @param c
	 * @return If 'c' is an empty location, i.e. a plain one where players and
	 *         monsters can go.
	 */
	public boolean isEmpty(char c);

	public boolean isWall(char c);

	public boolean isGrass(char c);

	public boolean isRawStair(boolean up, char c);

	public boolean isShallowWater(char c);

	public boolean isTrap(char c);

	public boolean isWater(char c);

	public char getChasm();

	public char getDoor();

	/**
	 * @return Characters that depict an empty walkable cell.
	 */
	public char getEmpty();

	public char getGrass();

	public char getGravas();

	public char getRawStair(boolean up);

	public char getWall();

	public char getWater();

	public char getShallowWater();

	public double getDefaultLightResistance();

	/**
	 * @param c
	 * @return The interpretation of {@code c}, if recognized.
	 */
	public /* @Nullable */ RawMapSymbol interpret(char c);

	public /* @Nullable */ char terpretni(RawMapSymbol rms);

	/**
	 * @author smelC
	 */
	public static enum RawMapSymbol {
		/*
		 * If this enum is extended, so should the implementation of 'interpret'
		 */
		CHASM, EMPTY, DOOR, GRASS, SHALLOW_WATER, STAIR_DOWN, STAIR_UP, WALL, WATER;
	}

	public static final IGridConfiguration DEFAULT_CONFIG = new DefaultGridConfiguration();

	/**
	 * @author smelC
	 */
	static final class DefaultGridConfiguration implements IGridConfiguration {

		private static final long serialVersionUID = 5013969701111367160L;

		@Override
		public boolean isChasm(char c) {
			return c == getChasm();
		}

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
		public boolean isRawStair(boolean up, char c) {
			return c == getRawStair(up);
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
		public boolean isTrap(char c) {
			/* Squidlib's convention */
			return Constants.TRAP == c;
		}

		@Override
		public char getChasm() {
			return Constants.CHASM;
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
		public char getGravas() {
			return Constants.GRAVAS;
		}

		@Override
		public char getRawStair(boolean up) {
			return up ? Constants.STAIR_UP : Constants.STAIR_DOWN;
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
			/* Ordered by (kindof) likeliness */
			if (isEmpty(c))
				return RawMapSymbol.EMPTY;
			else if (isWall(c))
				return RawMapSymbol.WALL;
			else if (isGrass(c))
				return RawMapSymbol.GRASS;
			else if (isShallowWater(c))
				return RawMapSymbol.SHALLOW_WATER;
			else if (isWater(c))
				return RawMapSymbol.WATER;
			else if (isChasm(c))
				return RawMapSymbol.CHASM;
			else if (isDoor(c) || Constants.SQUIDLIB_ADDITIONAL_DOOR == c)
				return RawMapSymbol.DOOR;
			else if (isRawStair(true, c))
				return RawMapSymbol.STAIR_UP;
			else if (isRawStair(false, c))
				return RawMapSymbol.STAIR_DOWN;
			else
				return null;
		}

		@Override
		public char terpretni(RawMapSymbol rms) {
			switch (rms) {
			case CHASM:
				return getChasm();
			case DOOR:
				return getDoor();
			case EMPTY:
				return getEmpty();
			case GRASS:
				return getGrass();
			case SHALLOW_WATER:
				return getShallowWater();
			case STAIR_DOWN:
				return getRawStair(false);
			case STAIR_UP:
				return getRawStair(true);
			case WALL:
				return getWall();
			case WATER:
				return getWater();
			}
			throw Utils.newUnmatchedISE(rms);
		}

		@Override
		public double getDefaultLightResistance() {
			return 0.25;
		}
	}
}
