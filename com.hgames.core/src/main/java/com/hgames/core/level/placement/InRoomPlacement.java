package com.hgames.core.level.placement;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import com.hgames.core.Global;
import com.hgames.core.level.ILevelBuildingInstructions;
import com.hgames.core.level.ILevelMapService;
import com.hgames.core.level.Level;
import com.hgames.core.pool.HPool;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.dungeon.Dungeon;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * Placement for stuff that are put in rooms. This class allows to share code
 * for the numerous stuff whose placement is done in two steps: first iterate
 * generically over rooms, then one each candidate coord; call a placement
 * specific method {@link #place(Coord, Object, boolean)}.
 * 
 * @author smelC
 * @param <T>
 *            The kind of stuff to place.
 */
public abstract class InRoomPlacement<I extends ILevelIdentifier, T> extends SkeletalPlacement<I> {

	public InRoomPlacement(Level<I, ?> level, ILevelBuildingInstructions instructions, IRNG stable, IRNG detail) {
		super(level, instructions, stable, detail);
	}

	/**
	 * Method to place {@code t} at a random collection, using
	 * {@link #withinZone(Zone)} to iterate over the dungeon's rooms and
	 * {@link #place(Coord, Object, boolean)} to place on a given location.
	 * 
	 * @param pool
	 * @param t
	 * @param dry
	 * @param watermark
	 *            The watermark of rooms to try, or anything negative to specify
	 *            that watermarked rooms should NOT be used.
	 * @return Whether {@code t} could be placed.
	 */
	public final boolean place(HPool pool, T t, int watermark, boolean dry) {
		final ArrayList<Zone> rooms = pool.obtainALZ();
		try {
			final ILevelMapService mapService = level.getMapService();
			final Dungeon dungeon = mapService.getDungeon();
			rooms.addAll(dungeon.getRooms());
			final int nbr = rooms.size();
			stable.shuffleInPlace(rooms);
			for (int i = 0; i < nbr; i++) {
				/* Candidate room */
				final Zone room = rooms.get(i);
				if (!mapService.compatibleWatermark(room, watermark))
					continue;
				/* Candidate coordinates within room */
				final List<Coord> coords = withinZone(room);
				final int nbc = coords.size();
				for (int j = 0; j < nbc; j++) {
					final Coord coord = coords.get(j);
					if (place(coord, t, dry)) {
						placed(coord, t, dry);
						if (!dry && Global.DEBUG)
							Global.infoLog(Tags.GENERATION, t + " placed at " + coord);
						return true;
					}
				}
			}
			return false;
		} finally {
			pool.freeALZ(rooms);
		}
	}

	/**
	 * @param coord
	 * @param t
	 * @param dry
	 * @return Whether {@code t} can be placed/was placed (according to {@code dry})
	 *         at {@code coord}.
	 */
	public abstract boolean place(Coord coord, T t, boolean dry);

	/**
	 * @param coords
	 * @param filter
	 *            an optional filter on indexes of {@code coords} that are
	 *            acceptable
	 * @param t
	 * @param dry
	 * @return Whether {@code t} can be placed/was placed (according to {@code dry})
	 *         in {@code coords}.
	 */
	public final boolean placeInList(List<Coord> coords, /* @Nullable */ BitSet filter, T t, boolean dry) {
		final int sz = coords.size();
		for (int i = 0; i < sz; i++) {
			if (filter != null && !filter.get(i))
				continue;
			final Coord coord = coords.get(i);
			if (place(coord, t, dry))
				return true;
		}
		return false;
	}

	/**
	 * @param zone
	 * @param t
	 * @param dry
	 * @return Whether {@code t} can be placed/was placed (according to {@code dry})
	 *         in {@code zone} (according to {@link #withinZone(Zone)}).
	 */
	public final boolean placeInZone(Zone zone, T t, boolean dry) {
		return placeInList(withinZone(zone), null, t, dry);
	}

	/**
	 * Like {@link #place(HPool, Object, boolean)} but works for a list of objects.
	 * 
	 * @param ts
	 *            The elements to place
	 * @param dry
	 * @param watermark
	 *            The watermark of rooms to try, or anything negative to specify
	 *            that watermarked rooms should NOT be used.
	 * @return The number of elements placed.
	 */
	public final int placeAll(HPool pool, List<T> ts, int watermark, boolean dry) {
		final int nbt = ts.size();
		int result = 0;
		if (nbt == 0)
			return result;
		final ArrayList<Zone> rooms = pool.obtainALZ();
		try {
			final ILevelMapService mapService = level.getMapService();
			final Dungeon dungeon = mapService.getDungeon();
			rooms.addAll(dungeon.getRooms());
			int nbr = rooms.size();
			int tidx = 0;
			nextT: while (result < nbt && tidx < nbt && 0 < nbr) {
				assert 0 <= tidx && tidx < nbt;
				stable.shuffleInPlace(rooms);
				/* Element to put */
				final T t = ts.get(tidx);
				for (int i = 0; i < nbr; i++) {
					/* Candidate room */
					final Zone room = rooms.get(i);
					if (!mapService.compatibleWatermark(room, watermark))
						continue;
					/* Candidate coordinates within room */
					final List<Coord> coords = withinZone(room);
					final int nbc = coords.size();
					for (int j = 0; j < nbc; j++) {
						final Coord c = coords.get(j);
						if (place(c, t, dry)) {
							placed(c, t, dry);
							result++;
							tidx++;
							if (!placeAllCanReuseRoom()) {
								rooms.remove(i);
								nbr--;
							}
							continue nextT;
						}
					}
				}
				/* Could not place some element, do not try next ones */
				break;
			}
			if (!dry && Global.DEBUG) {
				assert !ts.isEmpty();
				Global.infoLog(Tags.GENERATION,
						result + " " + ts.get(0).getClass().getSimpleName() + " placed (" + nbt + " requested)");
			}
			return result;
		} finally {
			pool.freeALZ(rooms);
		}
	}

	/**
	 * @param zshuffle
	 *            Whether to shuffle the zones
	 * @return An {@link Iterable} that is consistent with {@link #place} and
	 *         {@link #placeAll}.
	 */
	public final Iterable<Coord> getPlacementIterable(boolean zshuffle) {
		final Dungeon dungeon = level.getMapService().getDungeon();
		final Iterator<Zone> it;
		if (zshuffle) {
			final List<Zone> rooms = Lists.newArrayList(dungeon.getRooms());
			stable.shuffleInPlace(rooms);
			it = rooms.iterator();
		} else
			it = dungeon.getRooms().iterator();
		return new Iterable<Coord>() {
			@Override
			public Iterator<Coord> iterator() {
				return new Iterator<Coord>() {

					Iterator<Coord> current = null;

					@Override
					public boolean hasNext() {
						while (current == null || !current.hasNext()) {
							if (!it.hasNext())
								return false;
							final Zone next = it.next();
							current = withinZone(next).iterator();
						}
						assert current != null && current.hasNext();
						return true;
					}

					@Override
					public Coord next() {
						if (hasNext())
							return current.next();
						else
							throw new NoSuchElementException();
					}

					@Override
					public void remove() {
						throw new UnsupportedOperationException();
					}
				};
			}
		};
	}

	/**
	 * @param room
	 * @return The cells to iterate within a room.
	 */
	protected abstract List<Coord> withinZone(Zone room);

	/**
	 * Method called after {@link #place(Coord, Object, boolean)} returned
	 * {@code true}.
	 * 
	 * @param coord
	 * @param t
	 * @param dry
	 */
	protected void placed(Coord coord, T t, boolean dry) {
		/* Nothing done */
	}

	/**
	 * @return Whether {@link #placeAll} can place multiple instance of {@code T} in
	 *         the same room.
	 */
	protected abstract boolean placeAllCanReuseRoom();

}
