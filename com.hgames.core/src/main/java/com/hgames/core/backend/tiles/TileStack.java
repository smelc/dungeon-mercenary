package com.hgames.core.backend.tiles;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

import com.hgames.core.gridelement.IAnimate;

/**
 * @author smelC
 */
public interface TileStack {

	/** The animate at index {@code idx} or null if none */
	public /*@Nullable*/ IAnimate animate(int idx);

	/**
	 * Record that the last tile {@link #push pushed} is the one of {@code animate}.
	 * 
	 * @param animate
	 */
	public void animate(IAnimate animate);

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

		/** The animate in this stack, if any */
		private /* @Nullable */ IAnimate animate;
		/**
		 * The position of {@link #animate} in {@link #stack}. Only makes sense if
		 * {@link #animate} is non null.
		 */
		private /* @Nullable */ short animateIdx = -1;

		@Override
		public IAnimate animate(int idx) {
			return idx == animateIdx ? animate : null;
		}

		@Override
		public void animate(IAnimate animate) {
			assert this.animate == null && animateIdx < 0;
			this.animate = animate;
			this.animateIdx = (short) (stack.size() - 1);
			assert animate.isPlayer() || getLast().equals(animate.getMonsterKind().toTile());
		}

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
			if (animate != null) {
				animate = null;
				assert 0 <= animateIdx;
				animateIdx = -1;
			}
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
