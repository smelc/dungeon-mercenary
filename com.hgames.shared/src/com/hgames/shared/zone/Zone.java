package com.hgames.shared.zone;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import squidpony.squidmath.Coord;
import squidpony.squidmath.CoordPacker;

/**
 * Abstraction over a list of {@link Coord}. This allows to use list of coords
 * coming {@link CoordPacker} or regular {@link List lists}.
 * 
 * <p>
 * Zones are {@link Serializable}, but serialization doesn't change the internal
 * representation (some would want to pack {@link ListZone} into
 * {@link CoordPackerZone}s when serializing). I find that overzealous for a
 * simple interface. If you want your zones to be be packed when serialized,
 * create {@link CoordPackerZone} yourself.
 * </p>
 * 
 * @author smelC
 * 
 * @see CoordPacker
 */
public interface Zone extends Serializable {

	/**
	 * @return Whether this zone is empty.j
	 */
	public boolean isEmpty();

	/**
	 * @return The number of cells that this zone contains (the size
	 *         {@link #getAll()}).
	 */
	public int size();

	/**
	 * @param x
	 * @param y
	 * @return Whether this zone contains the coordinate (x,y).
	 */
	public boolean contains(int x, int y);

	/**
	 * @param c
	 * @return Whether this zone contains {@code c}.
	 */
	public boolean contains(Coord c);

	/**
	 * @return All cells in this zone.
	 */
	public List<Coord> getAll();

	/**
	 * A convenience partial implementation. Please try for all new
	 * implementations of {@link Zone} to be subtypes of this class. It usually
	 * prove handy at some point to have a common superclass.
	 * 
	 * @author smelC
	 */
	public static abstract class Skeleton implements Zone {

		private static final long serialVersionUID = 4436698111716212256L;

		@Override
		/* Convenience implementation, feel free to override */
		public boolean contains(Coord c) {
			return contains(c.x, c.y);
		}

	}

	/**
	 * A zone constructed by {@link CoordPacker}.
	 * 
	 * @author smelC
	 */
	public static class CoordPackerZone extends Skeleton {

		protected final short[] shorts;

		protected transient List<Coord> unpacked;

		private static final long serialVersionUID = -3718415979846804238L;

		public CoordPackerZone(short[] shorts) {
			this.shorts = shorts;
		}

		@Override
		public boolean isEmpty() {
			return CoordPacker.isEmpty(shorts);
		}

		@Override
		public int size() {
			return CoordPacker.count(shorts);
		}

		@Override
		public boolean contains(int x, int y) {
			return CoordPacker.regionsContain(shorts, CoordPacker.packOne(x, y));
		}

		@Override
		public List<Coord> getAll() {
			if (unpacked == null) {
				final Coord[] allPacked = CoordPacker.allPacked(shorts);
				unpacked = new ArrayList<Coord>(allPacked.length);
				for (Coord c : allPacked)
					unpacked.add(c);
			}
			return unpacked;
		}

		@Override
		public String toString() {
			return (unpacked == null ? shorts : unpacked).toString();
		}
	}

	/**
	 * A zone defined by a {@link List}.
	 * 
	 * @author smelC
	 */
	public class ListZone extends Skeleton {

		protected final List<Coord> coords;

		private static final long serialVersionUID = 1166468942544595692L;

		public ListZone(List<Coord> coords) {
			this.coords = coords;
		}

		@Override
		public boolean isEmpty() {
			return coords.isEmpty();
		}

		@Override
		public int size() {
			return coords.size();
		}

		@Override
		public boolean contains(Coord c) {
			return coords.contains(c);
		}

		@Override
		public boolean contains(int x, int y) {
			return coords.contains(Coord.get(x, y));
		}

		@Override
		public List<Coord> getAll() {
			return coords;
		}

		@Override
		public String toString() {
			return coords.toString();
		}
	}
}
