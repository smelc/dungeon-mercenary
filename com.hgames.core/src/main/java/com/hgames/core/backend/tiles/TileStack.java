package com.hgames.core.backend.tiles;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

/**
 * @author smelC
 */
public interface TileStack {

	/** @return Whether tile at {@code idx} is aware visible */
	public boolean aware(int idx);

	public void clear();

	public boolean contains(Tile tile);

	public TileStack deepClone();

	public Tile get(int idx);

	public /* @Nullable */ Tile getLast();

	public boolean isEmpty();

	public void push(Tile tile, boolean awareAffected);

	public int size();

	/**
	 * @author smelC
	 */
	public static class Impl implements TileStack {

		private final List<Tile> stack = new ArrayList<Tile>();
		/** Indexes in {@link #stack} that are aware visible, or null */
		private /*@Nullable*/ BitSet aware;

		@Override
		public boolean aware(int idx) {
			if (aware == null) return false;
			assert idx < stack.size();
			return aware.get(idx);
		}

		@Override
		public void clear() {
			stack.clear();
			if (aware != null) aware.clear();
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
		public void push(Tile tile, boolean awareAffected) {
			assert tile != null;
			stack.add(tile);
			if (awareAffected) {
				if (aware == null) aware = new BitSet();
				aware.set(stack.size() - 1);
			}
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
