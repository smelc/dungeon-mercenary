package com.hgames.shared.opensource.grid;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.opensource.gridelement.IGridElement;
import com.hgames.shared.opensource.gridelement.IStackedGridElements;
import com.hgames.shared.opensource.gridelement.IStackedGridElements.Kind;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.RNG;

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
	 *         is drawn @.
	 */
	public char[][] getCharMap();

	/**
	 * @return The map of elements. The dimensions are the width and the height,
	 *         as in {@link #getCharMap()}.
	 */
	public IStackedGridElements[][] getMap();

	/**
	 * @return The configuration.
	 */
	public GridConfiguration getConfiguration();

	/**
	 * @return This grid's colors.
	 */
	public GridColors getColors();

	/**
	 * Sets {@code ge} as walking in this grid. It must be compatible with the
	 * stuff at its location.
	 * 
	 * @param ge
	 * @throws IllegalStateException
	 *             If {@code ge} isn't compatible with the grid.
	 */
	public void setWalking(IGridElement ge);

	/**
	 * Moves {@code ge} by {@code d}. The move must be valid already.
	 * 
	 * @param ge
	 * @param d
	 */
	public void move(IGridElement ge, Direction d);

	/**
	 * A default implementation of {@link Grid}
	 * 
	 * @author Clément Hurlin
	 */
	public static class Impl implements Grid {

		protected final char[][] charMap;
		protected final IStackedGridElements[][] map;

		protected final GridConfiguration config;

		protected final GridColors colors;

		private Impl(char[][] charMap, IStackedGridElements[][] map, GridConfiguration gridConfig,
				GridColors colors) {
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
		public IStackedGridElements[][] getMap() {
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
		public void setWalking(IGridElement ge) {
			final int x = ge.getX();
			final int y = ge.getY();

			final IStackedGridElements there = map[x][y];

			final IStackedGridElements novel;
			final char toDraw;

			if (there == null) {
				novel = new IStackedGridElements.Stackable(null, null, ge, null, null);
				toDraw = ge.getSymbol();
			} else if (there.getKind() == Kind.WALL)
				throw new IllegalStateException("Cannot set player/monster on a wall");
			else if (there.getWalker() == null) {
				novel = there.addWalkerOrRider(ge);
				toDraw = ge.getSymbol();
			} else {
				throw new IllegalStateException(String.format("Cannot set %s walking on %s", ge, there));
			}

			map[x][y] = novel;
			charMap[x][y] = toDraw;
		}

		@Override
		public void move(IGridElement ge, Direction d) {
			final int xsrc = ge.getX();
			final int ysrc = ge.getY();
			final int xdest = xsrc + d.deltaX;
			final int ydest = ysrc + d.deltaY;

			final IStackedGridElements src = map[xsrc][ysrc];
			assert src != null;
			assert src.getKind() != IStackedGridElements.Kind.WALL;

			final IStackedGridElements dest = map[xdest][ydest];
			assert dest != null;
			assert dest.getKind() != IStackedGridElements.Kind.WALL;

			final IGridElement srcWalker = src.getWalker();
			final IGridElement srcRider = src.getRider();

			assert srcWalker != null;
			if (srcRider == null) {
				assert srcWalker == ge;
				/* Remove walker */
				map[xsrc][ysrc] = src.remove(false, false, true, false, false);
				/* Add walker */
				map[xdest][ydest] = dest.add();
			}
			else {
				if (ge == srcRider) {
					/* 'ge' is dismounting */
					map[xsrc][ysrc] = src.removeRider();
					map[xdest][ydest] = dest.addWalkerOrRider(ge);
				}
				else {
					assert ge == srcWalker;
					/* 'ge' is the walker, if there's something riding it, it moves too */
					map[xsrc][ysrc] = src.removeWalkerAndRider();
					map[xdest][ydest] = dest.addWalkerAndRider(ge, srcRider);
				}
			}
		}

		@Override
		public String toString() {
			return Grids.print(charMap);
		}
	}
}
