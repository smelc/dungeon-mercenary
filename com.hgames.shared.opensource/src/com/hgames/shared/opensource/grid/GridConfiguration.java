package com.hgames.shared.opensource.grid;

/**
 * The configuration of a grid. It describes what the symbols mean in grids,
 * i.e. {@code char[][]} arrays.
 * 
 * @author Clément Hurlin
 */
/* TODO Rename to GridSymbolsMeaning */
public interface GridConfiguration {

	/**
	 * @param c
	 * @return Whether {@code c} represents a wall.
	 */
	public boolean isWall(char c);

	/**
	 * @param above_
	 * @return Whether {@code c} represents water.
	 */
	public boolean isWater(char above_);

	/**
	 * @param c
	 * @return Whether a player or monster can be on {@code c}.
	 */
	public boolean isTraversable(char c);

	/* **************************************************************************************************** */

	/**
	 * squidlib's conventions.
	 */
	public static final GridConfiguration SquidLibConfiguration = new GridConfiguration() {

		@Override
		public boolean isWall(char c) {
			return Constants.WALL == c;
		}

		@Override
		public boolean isWater(char c) {
			return Constants.WATER == c;
		}

		@Override
		public boolean isTraversable(char c) {
			return !isWall(c);
		}
	};

}
