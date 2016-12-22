package com.hgames.shared;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Queue;

import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IMapCell;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidmath.Coord;
import squidpony.squidmath.PerlinNoise;

/**
 * @author smelC
 */
public class Utils {

	public static boolean isTrue(Boolean b) {
		return b != null && b.booleanValue();
	}

	public static String plural(int sz) {
		return sz == 1 ? "" : "s";
	}

	public static String capitalizeFirst(String s) {
		if (s == null)
			return null;
		final int len = s.length();
		if (len == 0)
			return s;
		else {
			final char fst = s.charAt(0);
			if (Character.isUpperCase(fst))
				return s;
			else
				return Character.toUpperCase(fst) + s.substring(1, len);
		}
	}

	/**
	 * @param iterable
	 * @return {@code iterable}'s first element.
	 * @throws NoSuchElementException
	 *             If {@code iterable} is empty.
	 */
	public static <T> T getFirst(Iterable<T> iterable) {
		if (iterable instanceof List) {
			/* Let's Avoid an allocation */
			final List<T> l = (List<T>) iterable;
			if (l.isEmpty())
				throw new NoSuchElementException();
			return l.get(0);
		} else
			return iterable.iterator().next();
	}

	/**
	 * @param it
	 * @return An approximation of the size of {@code it}.
	 */
	public static int guessSize(Iterable<?> it) {
		if (it instanceof Collection)
			return ((Collection<?>) it).size();
		else
			return 8;
	}

	public static <T> boolean containsOnly(List<T> l, T elem) {
		final int sz = l.size();
		if (l instanceof LinkedList && 4 < sz) {
			final Iterator<T> it = l.iterator();
			while (it.hasNext()) {
				if (it.next() != elem)
					return false;
			}
		} else {
			for (int i = 0; i < sz; i++) {
				if (l.get(i) != elem)
					return false;
			}
		}
		return true;
	}

	/**
	 * Removes elements from {@code l}, starting at its last index, until
	 * reaching {@code stopper}.
	 * 
	 * @param l
	 * @param stopper
	 * @return The number of elements removed.
	 */
	public static <T> int removeBackwardsUntil(List<T> l, T stopper) {
		int lastIdx = l.size() - 1;
		int rmed = 0;
		while (0 <= lastIdx) {
			final T last = l.get(lastIdx);
			if (last != stopper) {
				l.remove(lastIdx);
				lastIdx--;
				rmed++;
			} else
				break;
		}
		return rmed;
	}

	public static <T> int removeAfter(ArrayList<T> l, T stopper) {
		final int fst = firstIndexNot(l, stopper);
		int rmed = 0;
		if (fst < 0)
			/* Not found */
			return rmed;
		while (fst < l.size()) {
			l.remove(fst);
			rmed++;
		}
		return rmed;
	}

	/**
	 * @return The first index of {@code l} that doesn't contain {@code t}, or
	 *         -1 if none.
	 */
	public static int firstIndexNot(ArrayList<?> l, Object t) {
		final int sz = l.size();
		int i = 0;
		for (; i < sz; i++) {
			if (l.get(i) != t)
				break;
		}
		return i == sz ? -1 : i;
	}

	public static <T> ArrayList<T> newArrayListWithCapacity(int c) {
		final ArrayList<T> l = new ArrayList<T>(c);
		return l;
	}

	public static <T> ArrayList<T> newSingletonArrayList(/* @Nullable */T t) {
		final ArrayList<T> result = new ArrayList<T>(1);
		result.add(t);
		return result;
	}

	public static <T> ArrayList<T> newArrayList(Iterator<? extends T> it) {
		final ArrayList<T> result = new ArrayList<T>();
		while (it.hasNext())
			result.add(it.next());
		return result;
	}

	public static <T> Iterator<T> newCyclingIterator(final List<? extends T> list) {
		return new Iterator<T>() {

			int cur = 0;

			@Override
			public boolean hasNext() {
				return !list.isEmpty();
			}

			@Override
			public T next() {
				if (list.isEmpty())
					throw new NoSuchElementException();
				final T result = list.get(cur);
				cur++;
				if (cur == list.size())
					/* Reset */
					cur = 0;
				return result;
			}

			@Override
			public void remove() {
				list.remove(cur);
			}
		};
	}

	public static IllegalStateException newImplementMeISE() {
		return new IllegalStateException("TODO Implement me");
	}

	public static IllegalStateException newUnmatchedISE(Enum<?> e) {
		return new IllegalStateException("Unmatched value: " + e);
	}

	public static IllegalStateException newUnmatchedMapCellKind(IMapCell mc) {
		return new IllegalStateException("Unmatched value: " + mc.getMapCellKind());
	}

	public static IllegalStateException newBugComputationSize() {
		return new IllegalStateException("Bug in the computation of the cell size");
	}

	public static IllegalStateException newLevelBuildingFailure(int trials) {
		return new IllegalStateException(
				"I've generated " + trials + " levels but they were all wrong in some way, giving up");
	}

	public static <T> ArrayList<T> toArrayList(Queue<T> q) {
		final ArrayList<T> result = new ArrayList<T>(q.size());
		while (!q.isEmpty())
			result.add(q.remove());
		return result;
	}

	public static <T> ArrayList<T> toArrayList(T[] q) {
		final ArrayList<T> result = new ArrayList<T>(q.length);
		for (int i = 0; i < q.length; i++)
			result.add(q[i]);
		return result;
	}

	public static <T> HashSet<T> toHashSet(Queue<T> q) {
		final HashSet<T> result = new HashSet<T>(q.size());
		while (!q.isEmpty())
			result.add(q.remove());
		return result;
	}

	public static <T> HashSet<T> toHashSet(T[] q) {
		final HashSet<T> result = new HashSet<T>(q.length);
		for (int i = 0; i < q.length; i++)
			result.add(q[i]);
		return result;
	}

	public static int[] toArray(List<Integer> l) {
		final int[] result = new int[l.size()];
		int j = 0;
		for (int i : l)
			result[j++] = i;
		return result;
	}

	public static <E> ArrayList<E> uniformArrayList(E elem, int size) {
		final ArrayList<E> result = new ArrayList<E>(size);
		for (int i = 0; i < size; i++)
			result.add(elem);
		return result;
	}

	public static <E> void pourInto(E[] src, E[] dst) {
		final int max = Math.min(src.length, dst.length);
		for (int i = 0; i < max; i++)
			dst[i] = src[i];
	}

	public static <E> void pourInto(Queue<E> src, E[] dst) {
		int i = 0;
		while (!src.isEmpty() && i < dst.length)
			dst[i++] = src.poll();
	}

	public static int size(Iterable<?> it) {
		int result = 0;
		final Iterator<?> iterator = it.iterator();
		while (iterator.hasNext()) {
			iterator.next();
			result++;
		}
		return result;
	}

	public static boolean isEven(int i) {
		return i % 2 == 0;
	}

	public static <T> boolean hasNull(T[] ts) {
		for (T t : ts)
			if (t == null)
				return true;
		return false;
	}

	public static <T> int indexOf(T[] ts, T t, boolean useEgalEgal) {
		for (int i = 0; i < ts.length; i++) {
			if (t == null) {
				if (ts[i] == null)
					return i;
			}
			if (ts[i] == null)
				continue;
			if (useEgalEgal) {
				if (ts[i] == t)
					return i;
			} else if (ts[i].equals(t))
				return i;
		}
		return -1;
	}

	public static <T> IColoredString<T> setColorAt(IColoredString<T> ics, int idx, T color) {
		final IColoredString<T> result = IColoredString.Impl.create();

		boolean set = false;
		int jdx = 0;

		for (IColoredString.Bucket<T> bucket : ics) {
			final String btext = bucket.getText();
			final T bcolor = bucket.getColor();
			if (set) {
				/* No change */
				result.append(btext, bcolor);
			} else {
				/* Iterate over the bucket's content */
				final int blen = btext.length();
				for (int i = 0; i < blen; i++) {
					final char c = btext.charAt(i);
					final T color_;
					if (idx == jdx) {
						/* The spot */
						color_ = color;
						set = true;
					} else {
						color_ = bcolor;
					}
					result.append(c, color_);
					jdx++;
				}
			}
		}

		assert result.length() == ics.length();

		return result;
	}

	public static <T> /* @Nullable */ List<String> applyMarkup(List<IColoredString<T>> text,
			IMarkup<T> markup) {
		if (text == null)
			return null;

		final int tsz = text.size();
		final List<String> result = new ArrayList<>(tsz);
		if (text instanceof LinkedList) {
			for (IColoredString<T> ics : text)
				result.add(markup == null ? ics.toString() : ics.presentWithMarkup(markup));
		} else {
			for (int i = 0; i < tsz; i++) {
				final IColoredString<T> ics = text.get(i);
				result.add(markup == null ? ics.toString() : ics.presentWithMarkup(markup));
			}
		}
		return result;
	}

	/**
	 * @return A float in [0.0, 0.1]
	 */
	public static float getNoise(double perlinCounter, float x, float y) {
		/* Copied from SquidLib's DungeonUtility */
		return (float) (PerlinNoise.noise(x / 4.0, y / 4.0, perlinCounter / 25.0) * 0.1);
	}

	public static <T> T applyNoise(HColorCenter<T> hcc, T input, int x, int y, double perlinCounter) {
		final float noise = Utils.getNoise(perlinCounter, x, y);
		return hcc.add(input, noise, false);
	}

	/**
	 * Split {@code string} according to {@code sep}, and fills {@code acc} with
	 * the chunks.
	 * 
	 * @param string
	 * @param sep
	 * @param acc
	 *            A mutable list.
	 */
	/* This method is smart, as it does not tail-recursively split 'string' */
	public static void split(String string, String sep, List<String> acc) {
		int current = 0;

		final int slen = string.length();
		if (slen <= 0)
			return;

		final int sepLen = sep.length();

		while (true) {
			assert current < slen;
			final int nextSep = string.indexOf(sep, current);
			if (nextSep < 0) {
				/* The last bit */
				acc.add(string.substring(current));
				break;
			} else {
				acc.add(string.substring(current, nextSep));
				if (nextSep + sepLen < slen)
					current = nextSep + sepLen;
				else
					/* that was the last bit */
					break;
			}
		}
	}

	/**
	 * @author smelC
	 */
	public static enum Adjacency {
		AROUND, EXACT
	}

	/**
	 * @param coords
	 * @param x
	 * @param y
	 * @param considerExactAsAdjacent
	 * @return Whether {@code (x, y)} is adjacent to a member of {@code coords}.
	 */
	public static /* @Nullable */ Adjacency isAdjacent(/* @Nullable */ Collection<? extends Coord> coords,
			int x, int y, boolean considerExactAsAdjacent) {
		if (coords == null)
			return null;
		final Coord xy = Coord.get(x, y);
		if (considerExactAsAdjacent && coords.contains(xy))
			return Adjacency.EXACT;

		for (Coord coord : coords) {
			if (coord.isAdjacent(xy))
				return Adjacency.AROUND;
		}
		return null;
	}

	/**
	 * @author smelC
	 */
	public static class CoordAndDistance {

		public Coord c;
		public double distance;

		public static final Comparator<CoordAndDistance> COMP = new Comparator<CoordAndDistance>() {
			@Override
			public int compare(CoordAndDistance o1, CoordAndDistance o2) {
				return Double.compare(o1.distance, o2.distance);
			}
		};

		/**
		 * @param c
		 * @param distance
		 */
		public CoordAndDistance(Coord c, double distance) {
			this.c = c;
			this.distance = distance;
		}

	}

	public static String toString(String[] args) {
		final StringBuilder result = new StringBuilder(args.length * 8);
		for (int i = 0; i < args.length; i++) {
			result.append(args[i]);
			if (i < args.length - 1)
				result.append(" ");
		}
		return result.toString();
	}

}
