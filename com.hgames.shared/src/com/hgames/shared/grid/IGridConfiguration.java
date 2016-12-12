package com.hgames.shared.grid;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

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

	public char getHighGrass();

	public char getGravas();

	public char getRawStair(boolean up);

	public char getWall();

	public char getWater();

	public char getShallowWater();

	public double getDefaultLightResistance();

	/**
	 * @author smelC
	 */
	public static enum RawMapSymbol {
		/** The chasm symbol */
		CHASM(Constants.CHASM),
		/** The floor symbol */
		FLOOR(Constants.DOT),
		/** The door symbol */
		DOOR(Constants.DOOR),
		/** The grass symbol */
		GRASS(Constants.GRASS),
		/** The high grass symbol */
		HIGH_GRASS(Constants.HIGH_GRASS),
		/** The shallow water symbol */
		SHALLOW_WATER(Constants.SHALLOW_WATER),
		/** The stair down symbol */
		STAIR_DOWN(Constants.STAIR_DOWN),
		/** The stair up symbol */
		STAIR_UP(Constants.STAIR_UP),
		/** The wall symbol */
		WALL(Constants.WALL),
		/** The deep water symbol */
		DEEP_WATER(Constants.DEEP_WATER);

		public final char sym;

		private RawMapSymbol(char sym) {
			this.sym = sym;
		}

		// FIXME CH Rename me into 'getSym'
		public char toSym() {
			return sym;
		}

		public boolean acceptableForPathBetweenStairs() {
			switch (this) {
			case CHASM:
			case DEEP_WATER:
			case STAIR_DOWN:
			case STAIR_UP:
			case WALL:
				return false;
			case DOOR:
			case FLOOR:
			case GRASS:
			case HIGH_GRASS:
			case SHALLOW_WATER:
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public static /* @Nullable */ RawMapSymbol ofSym(char c) {
			for (RawMapSymbol rms : RawMapSymbol.values()) {
				if (rms.sym == c)
					return rms;
			}
			return null;
		}

		public static Set<Character> toChars() {
			final RawMapSymbol[] rmss = RawMapSymbol.values();
			final Set<Character> result = new HashSet<Character>(rmss.length);
			for (RawMapSymbol rms : rmss)
				result.add(rms.toSym());
			return result;
		}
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
		public char getHighGrass() {
			return Constants.HIGH_GRASS;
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
			return Constants.DEEP_WATER;
		}

		@Override
		public char getShallowWater() {
			/* SquidLib's convention */
			return Constants.SHALLOW_WATER;
		}

		@Override
		public double getDefaultLightResistance() {
			return 0.25;
		}
	}
}
