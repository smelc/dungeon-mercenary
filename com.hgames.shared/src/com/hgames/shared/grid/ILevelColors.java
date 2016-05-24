package com.hgames.shared.grid;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import com.hgames.shared.Utils;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.LiquidOrPlant;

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
	 * There is no method for the foreground. It is taken from empty cells.
	 * 
	 * @return The colors for closed doors.
	 */
	public List<C> getClosedDoorsBG();

	/**
	 * @param l
	 *            Whether foreground or background colors are requested.
	 * @return The possible colors of the walls.
	 */
	public List<C> getWalls(Layer l);

	/**
	 * @return The possible background colors of empty (walkable) cells.
	 */
	public List<C> getEmptyBG();

	/**
	 * @return The possible background colors of red carpet cells
	 *         (treasure/dangerous rooms).
	 */
	public List<C> getRedCarpetBG();

	public C getGrass(int i);

	public List<C> getHealths();

	public List<C> getWaters(Layer layer);

	public C getWater(Layer layer, int i);

	public C getTombs();

	public C getTorches();

	/**
	 * A basic implementation of {@link ILevelColors}.
	 * 
	 * @author smelC
	 */
	public static class Impl<C> implements ILevelColors<C> {

		protected final List<C> wallsFG;
		protected final List<C> wallsBG;
		protected final List<C> empty;

		protected final List<C> grasses;

		protected final List<C> healths;

		protected final List<C> watersBG;
		protected final List<C> watersFG;

		protected final List<C> closedDoorsBG;

		protected final C tombs;

		protected final C torches;

		protected final List<C> redCarpetBG;

		/**
		 * @param wallsFG
		 *            The foreground colors of walls.
		 * @param wallsBG
		 *            The background colors of walls.
		 * @param empty
		 *            The foreground colors of empty, walkable cells.
		 * @param grasses
		 *            The colors of grasses (see {@link LiquidOrPlant}).
		 * @param healths
		 *            The colors for health bars.
		 * @param watersBG
		 * @param watersFG
		 */
		public Impl(List<C> wallsFG, List<C> wallsBG, List<C> empty, List<C> grasses, List<C> healths,
				List<C> watersBG, List<C> watersFG, List<C> closedDoorsBG, C tombs, C torches,
				List<C> redCarpetBG) {
			this.wallsFG = wallsFG;
			this.wallsBG = wallsBG;
			this.empty = empty;
			this.grasses = grasses;
			this.healths = healths;
			this.watersBG = watersBG;
			this.watersFG = watersFG;
			this.closedDoorsBG = closedDoorsBG;
			this.tombs = tombs;
			this.torches = torches;
			this.redCarpetBG = redCarpetBG;
		}

		@Override
		public List<C> getClosedDoorsBG() {
			return closedDoorsBG;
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
		public List<C> getEmptyBG() {
			return empty;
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
		public List<C> getHealths() {
			return healths;
		}

		@Override
		public C getTombs() {
			return tombs;
		}

		@Override
		public C getTorches() {
			return torches;
		}

		@Override
		public List<C> getWaters(Layer l) {
			switch (l) {
			case BG:
				return watersBG;
			case FG:
				return watersFG;
			}
			throw Utils.newUnmatchedISE(l);
		}

		@Override
		public C getWater(Layer l, int i) {
			final List<C> waters = getWaters(l);
			final int sz = waters.size();
			return waters.get(i < sz ? i : i % sz);
		}

	}

	/**
	 * @author smelC
	 */
	public static class Builder {

		public Collection<IColor> wallsFG;
		public Collection<IColor> wallsBG;
		public Collection<IColor> empty;

		/** The default: some pretty opaque grey */
		public IColor inventoryBG = new IColor.Impl(50, 50, 50, 217);

		/** The default: fully opaque strong grey */
		public IColor inventoryMargin = new IColor.Impl(30, 30, 30);

		public Collection<IColor> closedDoorsBG;

		public final Collection<IColor> grasses;

		public final List<IColor> healths;

		public final List<IColor> watersBG;
		public final List<IColor> watersFG;

		public Collection<IColor> redCarpetBG;

		/* If a field is added, don't forget to complete 'mean' */

		public IColor tombs = new IColor.Impl(65, 65, 65);

		public IColor torches = new IColor.Impl(255, 0, 0);

		/**
		 * A fresh empty builder.
		 */
		public Builder() {
			grasses = new ArrayList<IColor>(8);
			grasses.add(new IColor.Impl(90, 227, 0));
			grasses.add(new IColor.Impl(80, 201, 0));
			grasses.add(new IColor.Impl(74, 185, 0));
			grasses.add(new IColor.Impl(62, 156, 0));
			grasses.add(new IColor.Impl(50, 125, 0));
			grasses.add(new IColor.Impl(40, 99, 0));
			grasses.add(new IColor.Impl(32, 79, 0));

			healths = new ArrayList<IColor>(8);

			healths.add(new IColor.Impl(200, 40, 40));
			final int rdec = 22;
			final int odec = 5;
			for (int i = 1; i <= 7; i++) {
				final IColor prev = healths.get(i - 1);
				healths.add(
						new IColor.Impl(prev.getRed() - rdec, prev.getGreen() - odec, prev.getBlue() - odec));
			}

			this.watersBG = new ArrayList<IColor>(5);
			watersBG.add(new IColor.Impl(28, 43, 137));
			watersBG.add(new IColor.Impl(45, 66, 153));
			watersBG.add(new IColor.Impl(48, 58, 147));
			watersBG.add(new IColor.Impl(17, 38, 112));
			watersBG.add(new IColor.Impl(30, 35, 135));

			this.watersFG = new ArrayList<IColor>(watersBG);

			this.redCarpetBG = new ArrayList<IColor>(3);
		}

		public static Builder mean(Builder l, int lweight, Builder r, int rweight) {
			final Builder result = new Builder();
			result.wallsFG = mean(l.wallsFG, lweight, r.wallsFG, rweight);
			result.wallsBG = mean(l.wallsBG, lweight, r.wallsBG, rweight);
			result.empty = mean(l.empty, lweight, r.empty, rweight);
			result.closedDoorsBG = mean(l.closedDoorsBG, lweight, r.closedDoorsBG, rweight);
			result.redCarpetBG = mean(l.redCarpetBG, lweight, r.redCarpetBG, rweight);
			return result;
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

		public void addEmpty(IColor c) {
			if (empty == null)
				empty = new ArrayList<>();
			empty.add(c);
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

		protected IColor buildOpaque(int r, int g, int b) {
			return new IColor.Impl(r, g, b, 255);
		}

		private static final int start = 2;
		private static final int increase = 5;

		private static Collection<IColor> mean(Collection<IColor> l, int lweight, Collection<IColor> r,
				int rweight) {
			if (l == null || r == null)
				return Collections.emptyList();
			final int lsz = l.size();
			final int rsz = r.size();
			final int bound = Math.min(lsz, rsz);
			final List<IColor> result = Utils.newArrayListWithCapacity(bound);
			final Iterator<IColor> lit = l.iterator();
			final Iterator<IColor> rit = r.iterator();
			for (int i = 0; i < bound; i++) {
				assert lit.hasNext();
				assert rit.hasNext();
				final IColor lc = lit.next();
				final IColor rc = rit.next();
				result.add(IColor.Impl.weightedMean(lc, lweight, rc, rweight));
			}
			return result;
		}

		public static List<IColor> computeLights(IColor stem) {
			final List<IColor> result = new ArrayList<>(10);
			IColor prev = IColor.Impl.setAlpha(stem, start);
			result.add(prev);
			for (int i = 1; i < 10; i++) {
				final IColor next = IColor.Impl.addAlpha(prev, increase);
				result.add(next);
				prev = next;
			}
			return result;
		}
	}

}
