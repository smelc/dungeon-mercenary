package com.hgames.shared.opensource.grid;

import java.awt.Point;
import java.util.NoSuchElementException;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidgrid.Direction;

import com.hgames.shared.opensource.Points;

/**
 * Useful instances of {@link GridIterator}.
 * 
 * @author Clément Hurlin
 */
public class GridIterators {

	/* **************************************************************************************************** */

	/**
	 * @author Clément Hurlin
	 */
	public static abstract class AbstractGridIterator implements GridIterator {

		protected final char[][] grid;

		/**
		 * The point whose character was returned by the previous call to
		 * {@link #next()}, or {@code null} if none.
		 */
		protected @Nullable Point previous;

		AbstractGridIterator(char[][] grid) {
			if (grid == null)
				throw new NullPointerException("Grid should not be null when constructing iterator over it");
			this.grid = grid;
			this.previous = null;
		}

		protected boolean gridIsEmpty() {
			return grid.length == 0 || grid[0].length == 0;
		}

		protected Character getPreviousCharacter() {
			return grid[previous.x][previous.y];
		}

		public String toString() {
			return previous == null ? "pristine iterator" : String.format("iterator after %d,%d", previous.x,
					previous.y);
		}
	}

	/* **************************************************************************************************** */

	/**
	 * Iterator that starts from the bottom left element of the grid, to the top
	 * right.
	 * 
	 * @author Clément Hurlin
	 */
	public static class BottomLeftToTopRight extends AbstractGridIterator {

		/**
		 * A fresh iterator.
		 * 
		 * @param grid
		 *            A grid build by squid lib's {@code DungeonGenerator}.
		 */
		public BottomLeftToTopRight(char[][] grid) {
			super(grid);
		}

		@Override
		public boolean hasNext() {
			if (previous == null)
				return !gridIsEmpty();
			else {
				/*
				 * Previous element is not on leftmost column or not on the
				 * leftmost colum's highest cell.
				 */
				return previous.x < grid.length - 1 || 0 < previous.y;
			}
		}

		@Override
		public Point next() {
			if (previous == null) {
				if (gridIsEmpty())
					throw new NoSuchElementException("Iterator on an empty grid has no next element");
				else {
					previous = Points.get(0, grid[0].length - 1);
					return previous;
				}
			} else {
				if (previous.x == grid.length - 1) {
					/* On the leftmost column */
					if (previous.y == 0)
						throw new NoSuchElementException(
								"Bottom left to top right iterator has no more element");
					else {
						previous = Points.get(0, previous.y - 1);
						return previous;
					}

				} else {
					previous = Points.get(previous.x + 1, previous.y);
					return previous;
				}
			}
		}

		/**
		 * @return Whether {@link #above()} would return an element (i.e. not
		 *         throw an exception).
		 */
		public boolean hasAbove() {
			return previous != null && 0 < previous.y;
		}

		/**
		 * @return The point above the last point returned by {@link #next()}.
		 * @throws IllegalStateException
		 *             If {@link #next()} wasn't called before.
		 * @throws NoSuchElementException
		 *             If there's no point above the last point returned by
		 *             {@link #next()}.
		 */
		public Point above() {
			if (previous == null)
				throw new IllegalStateException("next() should be called before above()");
			else {
				if (previous.y == 0)
					throw new NoSuchElementException("There's no element above the first row");
				else
					return Points.get(previous.x, previous.y - 1);
			}
		}

	}

	/* **************************************************************************************************** */

	/**
	 * An iterator that circles around a location, in a square-shape,
	 * counter-clockwise, starting at the east. This iterator can return
	 * locations that are outside the map.
	 * 
	 * @author Clément Hurlin
	 */
	public static class Square extends AbstractGridIterator {

		protected final int xstart;
		protected final int ystart;

		/** Invariant: less or equal to {@link #maxDistanceFromStart} */
		protected int distanceFromStart;

		protected int streakBound; // inclusive
		protected int indexInStreak;
		protected Direction direction;

		/** The maximum distance from the starting point */
		protected final int maxDistanceFromStart;

		/**
		 * A circling iterator around (x, y).
		 * 
		 * @param grid
		 * @param x
		 *            The starting x coordinate.
		 * @param y
		 *            The starting y coordinate.
		 */
		public Square(char[][] grid, int x, int y) {
			super(grid);
			this.xstart = x;
			this.ystart = y;

			final int width = grid.length;
			if (width == 0)
				throw new IllegalStateException("Cannot build a square iterator over an empty grid");
			final int height = grid[0].length;
			if (height == 0)
				throw new IllegalStateException("Cannot build a square iterator over an empty grid");
			this.maxDistanceFromStart = Math.max(Math.abs(x - width), Math.abs(x - height));
		}

		@Override
		public boolean hasNext() {
			return findNext(true) != null;
		}

		protected @Nullable Point findNext(boolean mute) {
			if (previous == null) {
				if (maxDistanceFromStart == 0)
					/* This is an empty iterator */
					return null;

				/* Iterator is pristine */
				return Points.get(xstart + 1, ystart);
			}

			final Point pprevious = previous;
			final int dfs = distanceFromStart;
			final int iis = indexInStreak;
			final Direction pdirection = direction;

			final Point result;
			if (direction == Direction.RIGHT && indexInStreak == streakBound) {
				/* Enlarge the square */
				if (distanceFromStart == maxDistanceFromStart)
					result = null;
				else {
					distanceFromStart++;
					result = Points.get(xstart + distanceFromStart, ystart);
				}
			} else {
				if (indexInStreak == streakBound) {
					/* Need to change the direction */
					indexInStreak = 0;
					direction = direction.counterClockwise().counterClockwise();
				} else {
					/* Continue in streak */
					indexInStreak++;
				}

				result = Points.get(previous.x + direction.deltaX, previous.y + direction.deltaY);
			}

			if (!mute) {
				previous = pprevious;
				distanceFromStart = dfs;
				indexInStreak = iis;
				direction = pdirection;
			}

			return result;
		}

		@Override
		public Point next() {
			final Point next = findNext(true);
			if (next == null)
				throw new NoSuchElementException();
			return next;
		}

	}

}
