package com.hgames.core.grid;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.lib.collection.pair.Pair;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;

/**
 * The colors within a level.
 * 
 * @author smelC
 * 
 * @param <C>
 *            The type of colors. Should very likely be a subtype {@link IColor}
 *            , but this class does not need to know it.
 */
public interface ILevelColors<C> {

	public C getChasm(Layer layer);

	public C getChasmNeighborBG();

	public C getDoorFG();

	/**
	 * @return The colors for closed doors.
	 */
	public List<C> getClosedDoorsBG();

	public C getOpenDoorsBG();

	/**
	 * @param l
	 *            Whether foreground or background colors are requested.
	 * @return The possible colors of the walls.
	 */
	public List<C> getWalls(Layer l);

	/**
	 * @return The possible background colors of empty (walkable) cells.
	 */
	public List<C> getFloorBG();

	/**
	 * @return The possible background colors of red carpet cells
	 *         (treasure/dangerous rooms).
	 */
	public List<C> getRedCarpetBG();

	public C getGrass(int i);

	/**
	 * @return Lighter color first
	 */
	public Pair<C, C> getHealths();

	public List<C> getWaters(boolean shallow, Layer layer);

	public C getWater(boolean shallow, Layer layer, int i);

	public C getTombs();

	public C getTorches();

	public ILevelColors<C> applyFilter(EndoFilter<C> f);

	/**
	 * The layer of the color, either the background or the foreground.
	 * 
	 * @author smelC
	 */
	public enum Layer {
		/** The background color */
		BG,
		/** The foreground color */
		FG,
	}

	/**
	 * @author smelC
	 * @param <T>
	 */
	public interface EndoFilter<T> {

		public T alter(T t);

	}

	/**
	 * A basic implementation of {@link ILevelColors}.
	 * 
	 * @author smelC
	 */
	public static class Impl<C> implements ILevelColors<C> {

		protected final List<C> wallsFG;
		protected final List<C> wallsBG;
		protected final List<C> floorsBG;

		protected final List<C> grasses;

		protected final Pair<C, C> healths;

		protected final List<C> deepWatersBG;
		protected final List<C> deepWatersFG;
		protected final List<C> shallowWatersBG;
		protected final List<C> shallowWatersFG;

		protected final C doorsFG;

		protected final List<C> closedDoorsBG;
		protected final C openDoorsBG;

		protected final C tomb;

		protected final C torch;

		protected final List<C> redCarpetBG;

		protected final C chasmBG;
		protected final C chasmFG;
		protected final C chasmNeighborBG;

		/**
		 * @param wallsFG
		 *            The foreground colors of walls.
		 * @param wallsBG
		 *            The background colors of walls.
		 * @param floorsBG
		 *            The foreground colors of empty, walkable cells.
		 * @param grasses
		 *            The colors of grasses (see {@link FloorTerrain}).
		 * @param healths
		 *            The colors for health bars.
		 * @param deepWatersBG
		 * @param deepWatersFG
		 */
		public Impl(List<C> wallsFG, List<C> wallsBG, List<C> floorsBG, List<C> grasses, Pair<C, C> healths,
				List<C> deepWatersBG, List<C> deepWatersFG, List<C> shallowWatersBG, List<C> shallowWatersFG,
				/* @Nullable */ C doorsFG, /* @Nullable */ C openDoorsBG, List<C> closedDoorsBG, C tomb,
				C torch, List<C> redCarpetBG, C chasmBG, C chasmFG, C chasmNeighborBG) {
			this.wallsFG = wallsFG;
			this.wallsBG = wallsBG;
			this.floorsBG = floorsBG;
			this.grasses = grasses;
			this.healths = healths;
			this.deepWatersBG = deepWatersBG;
			this.deepWatersFG = deepWatersFG;
			this.shallowWatersBG = shallowWatersBG;
			this.shallowWatersFG = shallowWatersFG;
			this.doorsFG = doorsFG == null ? wallsFG.get(0) : doorsFG;
			this.closedDoorsBG = closedDoorsBG;
			this.openDoorsBG = openDoorsBG == null ? wallsBG.get(0) : openDoorsBG;
			this.tomb = tomb;
			this.torch = torch;
			this.redCarpetBG = redCarpetBG;
			this.chasmBG = chasmBG;
			this.chasmFG = chasmFG;
			this.chasmNeighborBG = chasmNeighborBG;
		}

		@Override
		public C getChasm(ILevelColors.Layer layer) {
			switch (layer) {
			case BG:
				return chasmBG;
			case FG:
				return chasmFG;
			}
			throw Utils.newUnmatchedISE(layer);
		}

		@Override
		public C getChasmNeighborBG() {
			return chasmNeighborBG;
		}

		@Override
		public C getDoorFG() {
			return doorsFG;
		}

		@Override
		public List<C> getClosedDoorsBG() {
			return closedDoorsBG;
		}

		@Override
		public C getOpenDoorsBG() {
			return openDoorsBG;
		}

		@Override
		public List<C> getWalls(Layer l) {
			switch (l) {
			case BG:
				return wallsBG;
			case FG:
				return wallsFG;
			}
			throw new IllegalStateException("Unexhaustive match on " + l);
		}

		@Override
		public List<C> getFloorBG() {
			return floorsBG;
		}

		@Override
		public List<C> getRedCarpetBG() {
			return redCarpetBG;
		}

		@Override
		public C getGrass(int i) {
			final int sz = grasses.size();
			if (i < sz)
				return grasses.get(i);
			else
				return grasses.get(sz - 1);
		}

		@Override
		public Pair<C, C> getHealths() {
			return healths;
		}

		@Override
		public C getTombs() {
			return tomb;
		}

		@Override
		public C getTorches() {
			return torch;
		}

		@Override
		public List<C> getWaters(boolean shallow, Layer l) {
			switch (l) {
			case BG:
				return shallow ? shallowWatersBG : deepWatersBG;
			case FG:
				return shallow ? shallowWatersFG : deepWatersFG;
			}
			throw Utils.newUnmatchedISE(l);
		}

		@Override
		public C getWater(boolean shallow, Layer l, int i) {
			final List<C> waters = getWaters(shallow, l);
			final int sz = waters.size();
			return waters.get(i < sz ? i : i % sz);
		}

		@Override
		public ILevelColors<C> applyFilter(EndoFilter<C> f) {
			return new Impl<C>(applyFilter(f, wallsFG), applyFilter(f, wallsBG), applyFilter(f, floorsBG),
					applyFilter(f, grasses), applyFilter(f, healths), applyFilter(f, deepWatersBG),
					applyFilter(f, deepWatersFG), applyFilter(f, shallowWatersBG),
					applyFilter(f, shallowWatersFG), f.alter(doorsFG), f.alter(openDoorsBG),
					applyFilter(f, closedDoorsBG), f.alter(tomb), f.alter(torch), applyFilter(f, redCarpetBG),
					f.alter(chasmBG), f.alter(chasmFG), f.alter(chasmNeighborBG));
		}

		private List<C> applyFilter(EndoFilter<C> f, List<C> l) {
			final int bound = l.size();
			final List<C> result = new ArrayList<C>(bound);
			for (int i = 0; i < bound; ++i) {
				result.add(f.alter(l.get(i)));
			}
			return result;
		}

		private Pair<C, C> applyFilter(EndoFilter<C> f, Pair<C, C> p) {
			return new Pair<C, C>(f.alter(p.fst), f.alter(p.snd));
		}
	}

	/**
	 * @author smelC
	 */
	public static class Builder {

		/* /!\ If a field is added, don't forget to update 'mean' /!\ */

		public List<IColor> wallsFG;
		public List<IColor> wallsBG;
		public List<IColor> floorBG;

		/** The default: some pretty opaque grey */
		public final IColor inventoryBG = new ImmutableIColor(50, 50, 50, 217);

		/** The default: fully opaque strong grey */
		public final IColor inventoryMargin = new ImmutableIColor(30, 30, 30);

		/* Foreground of opened doors */
		// Top image of http://imgur.com/a/1Fg4O
		// new IColor.Impl(178, 153, 95);
		public /* @Nullable */ IColor doorsFG = null;

		/* /!\ If a field is added, don't forget to update 'mean' /!\ */

		public List<IColor> closedDoorsBG;
		private IColor openDoorsBG = null;

		public final List<IColor> grasses;

		public final Pair<IColor, IColor> healths;

		public final List<IColor> deepWatersBG;
		public final List<IColor> deepWatersFG;

		/* /!\ If a field is added, don't forget to update 'mean' /!\ */

		public List<IColor> redCarpetBG;

		/* If a field is added, don't forget to complete 'mean' */

		public IColor tombs = ImmutableIColor.newUniformOpaque(65);

		public IColor torches = new ImmutableIColor(255, 0, 0);

		public final IColor chasmBG = ImmutableIColor.newUniformOpaque(14);

		/* The default */
		public IColor chasmFG = ImmutableIColor.newUniformOpaque(51);

		/* /!\ If a field is added, don't forget to update 'mean' /!\ */

		/**
		 * A fresh empty builder.
		 */
		public Builder() {
			grasses = new ArrayList<IColor>(8);
			grasses.add(new ImmutableIColor(90, 227, 0));
			grasses.add(new ImmutableIColor(80, 201, 0));
			grasses.add(new ImmutableIColor(74, 185, 0));
			grasses.add(new ImmutableIColor(62, 156, 0));
			grasses.add(new ImmutableIColor(50, 125, 0));
			grasses.add(new ImmutableIColor(40, 99, 0));
			grasses.add(new ImmutableIColor(32, 79, 0));

			final IColor remaining = new ImmutableIColor(100, 20, 20);
			final IColor full = new ImmutableIColor(200, 40, 40);
			healths = Pair.of(remaining, full);

			this.deepWatersBG = new ArrayList<IColor>(5);
			deepWatersBG.add(new ImmutableIColor(28, 43, 137));
			deepWatersBG.add(new ImmutableIColor(45, 66, 153));
			deepWatersBG.add(new ImmutableIColor(48, 58, 147));
			deepWatersBG.add(new ImmutableIColor(17, 38, 112));
			deepWatersBG.add(new ImmutableIColor(30, 35, 135));

			this.deepWatersFG = new ArrayList<IColor>(deepWatersBG);

			this.redCarpetBG = new ArrayList<IColor>(3);
		}

		public static Builder mean(Builder l, int lweight, Builder r, int rweight) {
			final Builder result = new Builder();
			result.wallsFG = mean(l.wallsFG, lweight, r.wallsFG, rweight);
			result.wallsBG = mean(l.wallsBG, lweight, r.wallsBG, rweight);
			result.floorBG = mean(l.floorBG, lweight, r.floorBG, rweight);
			result.closedDoorsBG = mean(l.closedDoorsBG, lweight, r.closedDoorsBG, rweight);
			result.openDoorsBG = ImmutableIColor.weightedMean(l.openDoorsBG, lweight, r.openDoorsBG, rweight);
			clearAndMean(result.grasses, l.grasses, lweight, r.grasses, rweight);
			result.redCarpetBG = mean(l.redCarpetBG, lweight, r.redCarpetBG, rweight);
			clearAndMean(result.deepWatersBG, l.deepWatersBG, lweight, r.deepWatersBG, rweight);
			clearAndMean(result.deepWatersFG, l.deepWatersFG, lweight, r.deepWatersFG, rweight);
			result.tombs = ImmutableIColor.weightedMean(l.tombs, lweight, r.tombs, rweight);
			result.torches = ImmutableIColor.weightedMean(l.torches, lweight, r.torches, rweight);
			result.chasmFG = ImmutableIColor.weightedMean(l.chasmFG, lweight, r.chasmFG, rweight);
			result.doorsFG = ImmutableIColor.weightedMean(l.doorsFG, lweight, r.doorsFG, rweight);
			return result;
		}

		private static void clearAndMean(List<IColor> acc, List<IColor> l, int lweight, List<IColor> r,
				int rweight) {
			acc.clear();
			acc.addAll(mean(l, lweight, r, rweight));
		}

		public void addWallFG(IColor c) {
			if (wallsFG == null)
				wallsFG = new ArrayList<>();
			wallsFG.add(c);
		}

		public void addWallBG(IColor c) {
			if (wallsBG == null)
				wallsBG = new ArrayList<>();
			wallsBG.add(c);
		}

		public void addFloorBG(IColor c) {
			if (floorBG == null)
				floorBG = new ArrayList<>();
			floorBG.add(c);
		}

		public void addClosedDoorBG(IColor c) {
			if (closedDoorsBG == null)
				closedDoorsBG = new ArrayList<>();
			closedDoorsBG.add(c);
		}

		public void addRedCarpetBG(IColor c) {
			if (redCarpetBG == null)
				redCarpetBG = new ArrayList<>();
			redCarpetBG.add(c);
		}

		public void setDoorFG(IColor c) {
			doorsFG = c;
		}

		public List<IColor> getShallowWaters(Layer l) {
			List<IColor> source = null;
			switch (l) {
			case BG:
				source = deepWatersBG;
				break;
			case FG:
				source = deepWatersFG;
				break;
			}
			if (source == null)
				throw Utils.newUnmatchedISE(l);

			final int bound = source.size();
			final List<IColor> result = new ArrayList<IColor>(bound);
			final int lighter = getShallowWaterLighter();
			for (int i = 0; i < bound; ++i) {
				final IColor src = source.get(i);
				result.add(ImmutableIColor.whiteify(src, lighter));
			}
			return result;
		}

		public IColor getChasmNeighborBG() {
			return floorBG.get(0);
		}

		public IColor getOpenDoorsBG() {
			return openDoorsBG == null ? wallsBG.get(0) : openDoorsBG;
		}

		protected int getShallowWaterLighter() {
			return 50;
		}

		protected IColor buildOpaque(int r, int g, int b) {
			return new ImmutableIColor(r, g, b, 255);
		}

		private static final int start = 2;
		private static final int increase = 5;

		private static List<IColor> mean(List<IColor> l, int lweight, List<IColor> r, int rweight) {
			if (l == null)
				return r;
			if (r == null)
				return l;
			final int lsz = l.size();
			final int rsz = r.size();
			final int bound = Math.min(lsz, rsz);
			final List<IColor> result = new ArrayList<IColor>(bound);
			for (int i = 0; i < bound; i++) {
				final IColor lc = l.get(i);
				final IColor rc = r.get(i);
				result.add(ImmutableIColor.weightedMean(lc, lweight, rc, rweight));
			}
			return result;
		}

		public static List<IColor> computeLights(IColor stem) {
			final List<IColor> result = new ArrayList<>(10);
			IColor prev = ImmutableIColor.setAlpha(stem, start);
			result.add(prev);
			for (int i = 1; i < 10; i++) {
				final IColor next = ImmutableIColor.addAlpha(prev, increase);
				result.add(next);
				prev = next;
			}
			return result;
		}
	}

}
