package com.hgames.shared.opensource.grid;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.FOV;
import squidpony.squidmath.RNG;

import com.hgames.shared.opensource.gridelement.IGridElement;
import com.hgames.shared.opensource.gridelement.IStackedGridElements;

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
	 * @return The map of characters, but the FOV must be applied before drawing
	 *         it. Correct w.r.t. to {@link #getMap()}. It disambiguates w.r.t
	 *         {@link #getMap()} when there are multiple elements on a location.
	 *         For example, a player (@) on a trap (^) is drawn @.
	 */
	public char[][] getCharMap();

	/**
	 * @return The map of elements. The dimensions are the width and the height,
	 *         as in {@link #getCharMap()}. This map cannot contain a
	 *         {@code null} element.
	 */
	public IStackedGridElements[][] getMap();

	/**
	 * @return The configuration.
	 */
	public GridConfiguration getConfiguration();

	/**
	 * @return This grid's colors.
	 */
	public IGridColors getColors();

	/**
	 * Sets {@code sge} at (x,y) in the reference returned by {@link #getMap()}.
	 * 
	 * @param x
	 * @param y
	 * @param sge
	 */
	public void set(int x, int y, IStackedGridElements sge);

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
	 * @param x
	 * @param y
	 * @return The FOV from position {@code (x,y)}.
	 */
	public double[][] calculateFOV(int x, int y);

	/**
	 * A default implementation of {@link Grid}
	 * 
	 * @author Clément Hurlin
	 */
	public static class Impl implements Grid {

		/**
		 * The projection of {@link #map}'s
		 * {@link IStackedGridElements#toDraw(GridConfiguration)}. It MUST be
		 * updated when {@link #map} changes.
		 */
		protected final char[][] charMap;

		protected final IStackedGridElements[][] map;

		/**
		 * The map to compute the FOV. This map is given to methods in
		 * {@link FOV}. This map MUST be updated when {@link #map} is.
		 */
		protected final double[][] fovMap;

		protected final GridConfiguration config;

		protected final IGridColors colors;

		private Impl(char[][] charMap, IStackedGridElements[][] map, GridConfiguration gridConfig,
				IGridColors colors) {
			this.charMap = charMap;
			this.map = map;
			this.config = gridConfig;
			this.colors = colors;
			final int width = charMap.length;
			final int height = width == 0 ? 0 : charMap[0].length;
			this.fovMap = new double[width][height];
			for (int x = 0; x < width; x++) {
				for (int y = 0; y < height; y++)
					fovMap[x][y] = map[x][y].getResistance();
			}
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
				IGridColors gridColors) {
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
		public IGridColors getColors() {
			return colors;
		}

		@Override
		public void set(int x, int y, IStackedGridElements sge) {
			map[x][y] = sge;
			charMap[x][y] = sge.toDraw(config);
			fovMap[x][y] = sge.getResistance();
		}

		@Override
		public void setWalking(IGridElement ge) {
			final int x = ge.getX();
			final int y = ge.getY();

			final IStackedGridElements.Stackable there;
			{
				final IStackedGridElements there_ = map[x][y];
				if (there_ == null)
					there = null;
				else {
					if (there_.getKind() == IStackedGridElements.Kind.WALL)
						throw new IllegalStateException(String.format(
								"Cannot set walking element (%s) on a wall (%s)", ge, there_));
					there = (IStackedGridElements.Stackable) there_;
				}
			}

			final IStackedGridElements novel;

			if (there == null) {
				novel = new IStackedGridElements.Stackable(null, null, ge, null, null);
			} else if (there.getWalker() == null) {
				novel = there.addWalkerOrRider(ge);
			} else
				throw new IllegalStateException(String.format("Cannot set %s walking on %s", ge, there));

			map[x][y] = novel;
			charMap[x][y] = novel.toDraw(config);
			fovMap[x][y] = novel.getResistance();
		}

		@Override
		public void move(IGridElement ge, Direction d) {
			final int xsrc = ge.getX();
			final int ysrc = ge.getY();
			final int xdest = xsrc + d.deltaX;
			final int ydest = ysrc + d.deltaY;

			final IStackedGridElements.Stackable src;
			{
				final IStackedGridElements src_ = map[xsrc][ysrc];
				assert src_ != null;
				assert src_.getKind() != IStackedGridElements.Kind.WALL;
				src = (IStackedGridElements.Stackable) src_;
			}

			final IStackedGridElements.Stackable dest;
			{
				final IStackedGridElements dest_ = map[xdest][ydest];
				assert dest_ != null;
				assert dest_.getKind() != IStackedGridElements.Kind.WALL;
				dest = (IStackedGridElements.Stackable) dest_;
			}
			final IGridElement destWalker = dest.getWalker();

			final IGridElement srcWalker = src.getWalker();
			final IGridElement srcRider = src.getRider();

			assert srcWalker != null;

			final IStackedGridElements newSrc;
			final IStackedGridElements.Stackable newDest;

			if (srcRider == null) {
				assert srcWalker == ge;
				/* Remove walker */
				newSrc = src.remove(false, false, true, false, false);
				/* Add walker */
				newDest = dest.add(null, null, srcWalker, null, null);
			} else {
				if (ge == srcRider) {
					/* 'ge' is dismounting */
					newSrc = src.remove(false, true, false, false, false);
					if (dest.getRider() != null)
						throw new IllegalStateException(
								"Cannot move a player/monster to a location with a rider");
					final IGridElement destRider = destWalker == null ? null : ge;
					final IGridElement newDestWalker = destWalker == null ? ge : null;
					newDest = dest.add(null, newDestWalker, destRider, null, null);
				} else {
					assert ge == srcWalker;
					/*
					 * 'ge' is the walker, if there's something riding it, it
					 * moves too
					 */
					newSrc = src.remove(false, srcRider != null, true, false, false);
					newDest = dest.add(null, srcRider, ge, null, null);
				}
			}

			/* Do the changes */
			map[xsrc][ysrc] = newSrc;
			charMap[xsrc][ysrc] = newSrc.toDraw(config);
			fovMap[xsrc][ysrc] = newSrc.getResistance();

			ge.setXY(xdest, ydest);

			assert newDest.getWalker() == ge || newDest.getRider() == ge;

			map[xdest][ydest] = newDest;
			charMap[xdest][ydest] = newDest.toDraw(config);
			fovMap[xdest][ydest] = newDest.getResistance();
		}

		@Override
		public double[][] calculateFOV(int x, int y) {
			return new FOV().calculateFOV(fovMap, x, y);
		}

		@Override
		public String toString() {
			return Grids.print(charMap);
		}
	}
}
