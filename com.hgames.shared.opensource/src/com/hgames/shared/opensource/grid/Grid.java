package com.hgames.shared.opensource.grid;

/**
 * A map, and all information to draw it.
 * 
 * @author Clément Hurlin
 */
public interface Grid {

	/**
	 * @return The map to draw.
	 */
	public char[][] getMap();

	/**
	 * @return The configuration.
	 */
	public GridConfiguration getConfiguration();

	/**
	 * @return This grid's colors.
	 */
	public GridColors getColors();

	/* **************************************************************************************************** */

	/**
	 * A default implementation of {@link Grid}
	 * 
	 * @author Clément Hurlin
	 */
	public static class Impl implements Grid {

		protected final char[][] map;

		protected final GridConfiguration gridConfig;

		protected final GridColors gridColors;

		public Impl(char[][] map, GridConfiguration gridConfig, GridColors gridColors) {
			this.map = map;
			this.gridConfig = gridConfig;
			this.gridColors = gridColors;
		}

		@Override
		public char[][] getMap() {
			return map;
		}

		@Override
		public GridConfiguration getConfiguration() {
			return gridConfig;
		}

		@Override
		public GridColors getColors() {
			return gridColors;
		}

		@Override
		public String toString() {
			return Grids.print(map);
		}
	}
}
