package com.hgames.shared.opensource.grid;

import java.awt.Point;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Iterators over instances of {@code char[][]}.
 * 
 * @author Clément Hurlin
 */
public interface GridIterator extends Iterator<Point> {

	/**
	 * @return Whether {@link #above()} would return an element (i.e. not throw
	 *         an exception).
	 */
	public boolean hasAbove();

	/**
	 * @return The point above the last point returned by
	 *         {@link #next()}.
	 * @throws IllegalStateException
	 *             If {@link #next()} wasn't called before.
	 * @throws NoSuchElementException
	 *             If there's no point above the last point returned by
	 *             {@link #next()}.
	 */
	public Point above();

}