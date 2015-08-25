package com.hgames.shared.opensource.grid;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.opensource.gridelement.IGridElement;

/**
 * The configuration of a grid. It describes what the symbols mean in grids,
 * i.e. {@code char[][]} arrays.
 * 
 * @author Clément Hurlin
 */
public interface IGridConfiguration {

	/**
	 * @param c
	 * @return If 'c' is an empty location, i.e. a plain one where players and
	 *         monsters can go.
	 */
	public default boolean isEmpty(char c) {
		return c == getEmpty();
	}

	public boolean isWall(char c);

	public boolean isWater(char c);

	public boolean isTrap(char c);

	/**
	 * @param c
	 * @return {code true} if {@code c} is neither a monster nor a player.
	 */
	public default boolean isInanimate(char c) {
		return isWall(c) || isWater(c) || isTrap(c);
	}

	/**
	 * @param c
	 * @return Whether a player or monster can be on {@code c}.
	 */
	public boolean isTraversable(char c);

	/**
	 * @return Characters that depict an empty walkable cell.
	 */
	public char getEmpty();

	/**
	 * @param ges
	 * @return What to draw when there are all {@code ges} elements on a
	 *         location. Or {@code null} to draw nothing.
	 */
	public @Nullable default Character draw(IGridElement[] ges) {
		switch (ges.length) {
		case 0:
			return '.';
		case 1:
			return ges[0].getSymbol();
		default:
			Character c = null;
			int nbInanimate = 0;
			for (IGridElement ge : ges) {
				final char sym = ge.getSymbol();
				if (isInanimate(sym)) {
					nbInanimate++;
					if (nbInanimate == 2)
						throw new IllegalStateException(
								"Two inanimate objects should not be at the same location");
					if (c == null)
						c = sym;
				} else
					c = sym;
			}
			return c;
		}
	}

	public static final IGridConfiguration DEFAULT_CONFIG = new IGridConfiguration() {

		@Override
		public boolean isEmpty(char c) {
			/* Squidlib's convention */
			return Constants.DOT == c;
		}

		@Override
		public boolean isWall(char c) {
			/* Squidlib's convention */
			return Constants.WALL == c;
		}

		@Override
		public boolean isWater(char c) {
			/* Squidlib's convention */
			return Constants.WATER == c;
		}

		@Override
		public boolean isTrap(char c) {
			/* Squidlib's convention */
			return Constants.TRAP == c;
		}

		@Override
		public boolean isTraversable(char c) {
			return !isWall(c);
		}

		@Override
		public char getEmpty() {
			/* squidlib-compliant */
			return Constants.DOT;
		}

	};

}
