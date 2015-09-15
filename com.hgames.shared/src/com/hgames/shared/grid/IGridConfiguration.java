package com.hgames.shared.grid;

import com.hgames.shared.gridelement.IStackedGridElements;

/**
 * The configuration of a grid. It describes what the symbols mean in grids,
 * i.e. {@code char[][]} arrays. This type is used when initializing grids, afterwards
 * {@link IStackedGridElements} takes control.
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
	 * @return Whether a player or monster can be on {@code c}.
	 */
	public boolean isTraversable(char c);

	/**
	 * @return Characters that depict an empty walkable cell.
	 */
	public char getEmpty();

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
