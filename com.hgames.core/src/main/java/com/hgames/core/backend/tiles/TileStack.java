package com.hgames.core.backend.tiles;

import java.util.ArrayList;
import java.util.List;

/**
 * @author smelC
 */
public interface TileStack {

	public void clear();

	public TileStack deepClone();

	public void push(Tile tile);

	/**
	 * @author smelC
	 */
	public static class Impl implements TileStack {

		private final List<Tile> stack = new ArrayList<Tile>();

		@Override
		public void clear() {
			stack.clear();
		}

		@Override
		public TileStack deepClone() {
			final TileStack.Impl result = new TileStack.Impl();
			result.stack.addAll(stack);
			return result;
		}

		@Override
		public void push(Tile tile) {
			stack.add(tile);
		}

		@Override
		public String toString() {
			return stack.toString();
		}

	}

}
