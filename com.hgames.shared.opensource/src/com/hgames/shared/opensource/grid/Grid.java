package com.hgames.shared.opensource.grid;

import squidpony.squidmath.RNG;

import com.hgames.shared.opensource.gridelement.IGridElement;

/**
 * A map, and all information to draw it.
 * 
 * <p>
 * This class decides how to draw an element. At most two elements can be in the
 * same place, either an inanimate and an animate one (player/monster on a
 * trap), or two animate ones (that must be players)(dwarf on dragon).
 * </p>
 * 
 * @author Clément Hurlin
 */
public interface Grid {

	/**
	 * @return The map to draw. Correct w.r.t. to {@link #getMap()}. It
	 *         disambiguates w.r.t {@link #getMap()} when there are multiple
	 *         elements on a location. For example, a player (@) on a trap (^)
	 *         is drawn
	 * @.
	 */
	public char[][] getCharMap();

	/**
	 * @return The map of elements. The first two dimensions are the width and
	 *         the height, as in {@link #getCharMap()}, the third is the list of
	 *         {@link IGridElement} at the coordinate considered. For example,
	 *         if a player is on a trap, there are two elements on a cell.
	 */
	public IGridElement[][][] getMap();

	/**
	 * @return The configuration.
	 */
	public GridConfiguration getConfiguration();

	/**
	 * @return This grid's colors.
	 */
	public GridColors getColors();

	/**
	 * Sets {@code ge} in this grid. It must be compatible with the stuff at
	 * this location.
	 * 
	 * @param ge
	 * @throws IllegalStateException
	 *             If {@code ge} isn't compatible with the grid.
	 */
	public void setElement(IGridElement ge);

	/* **************************************************************************************************** */

	/**
	 * A default implementation of {@link Grid}
	 * 
	 * @author Clément Hurlin
	 */
	public static class Impl implements Grid {

		protected final char[][] charMap;
		protected final IGridElement[][][] map;

		protected final GridConfiguration config;

		protected final GridColors colors;

		private Impl(char[][] charMap, IGridElement[][][] map, GridConfiguration gridConfig, GridColors colors) {
			this.charMap = charMap;
			this.map = map;
			this.config = gridConfig;
			this.colors = colors;
		}

		/**
		 * @param detail
		 *            A rng that doesn't matter for stability, seed-wise.
		 * @param charMap
		 * @param gc
		 * @param gridColors
		 * @return A {@link Grid} corresponding to {@link charMap}.
		 */
		public static Grid createNewMonsterLessGrid(RNG detail, char[][] charMap, GridConfiguration gc,
				GridColors gridColors) {
			return new Impl(charMap, gc.build(detail, gridColors, charMap), gc, gridColors);
		}

		@Override
		public char[][] getCharMap() {
			return charMap;
		}

		@Override
		public IGridElement[][][] getMap() {
			return map;
		}

		@Override
		public GridConfiguration getConfiguration() {
			return config;
		}

		@Override
		public GridColors getColors() {
			return colors;
		}

		@Override
		/*
		 * If there are two stacked elements (there cannot be more), if there's
		 * an inanimate one, the other's symbol is used. If thery are both
		 * creatures (i.e. animate), they must both be players, in which case
		 * '@' is drawn.
		 */
		public void setElement(IGridElement ge) {
			final int x = ge.getX();
			final int y = ge.getY();
			final IGridElement[] there = map[x][y];
			final IGridElement[] novel;
			final char toDraw;
			if (there == null || there.length == 0) {
				novel = new IGridElement[1];
				novel[0] = ge;
				toDraw = ge.getSymbol();
			} else if (there.length == 1) {
				if (there[0] == null) {
					there[0] = ge;
					novel = there;
					toDraw = ge.getSymbol();
				} else {
					novel = new IGridElement[2];
					novel[0] = there[0];
					novel[1] = ge;
					toDraw = toDraw(novel[0], novel[1]);
				}
			} else {
				throw new IllegalStateException(String.format(
						"Cannot stack more than 2 objects (trying: %d)", there.length + 1));
			}

			charMap[x][y] = toDraw;
		}

		/**
		 * @param e1
		 * @param e2
		 * @return The character to draw when {@code e1} and {@code e2} are in
		 *         the same location.
		 */
		protected char toDraw(IGridElement e1, IGridElement e2) {
			final char e1sym = e1.getSymbol();
			final char e2sym = e2.getSymbol();
			if (config.isInanimate(e1sym)) {
				return e2sym;
			} else {
				if (config.isInanimate(e2sym))
					throw new IllegalStateException("Two inanimate objects cannot be stacked");
				else {
					if (e1.isPlayer() && e2.isPlayer())
						return e1sym;
					else
						throw new IllegalStateException("Two stacked aninmate objects should be players");
				}
			}
		}

		@Override
		public String toString() {
			return Grids.print(charMap);
		}
	}
}
