package com.hgames.core.backend.tiles;

import java.util.ArrayList;
import java.util.List;

/**
 * @author smelC
 */
public interface TileStack {

	public void clear();

	public boolean contains(Tile tile);

	public TileStack deepClone();

	public Tile get(int idx);

	public /* @Nullable */ Tile getLast();

	public boolean isEmpty();

	public void push(Tile tile);

	public int size();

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
		public boolean contains(Tile tile) {
			return stack.contains(tile);
		}

		@Override
		public TileStack deepClone() {
			final TileStack.Impl result = new TileStack.Impl();
			result.stack.addAll(stack);
			return result;
		}

		@Override
		public Tile get(int idx) {
			return stack.get(idx);
		}

		@Override
		public /* @Nullable */ Tile getLast() {
			return stack.isEmpty() ? null : stack.get(stack.size() - 1);
		}

		@Override
		public boolean isEmpty() {
			return stack.isEmpty();
		}

		@Override
		public void push(Tile tile) {
			assert tile != null;
			stack.add(tile);
		}

		@Override
		public int size() {
			return stack.size();
		}

		@Override
		public String toString() {
			return stack.toString();
		}

	}

}
