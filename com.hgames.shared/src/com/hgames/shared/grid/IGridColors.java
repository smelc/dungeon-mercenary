package com.hgames.shared.grid;

import java.awt.Color;
import java.util.List;

import com.google.common.collect.ImmutableList;

/**
 * The colors within a grid.
 * 
 * @author Clément Hurlin
 */
public interface IGridColors {

	/**
	 * The layer of the color, either the background or the foreground.
	 * 
	 * @author Clément Hurlin
	 */
	public enum Layer {
		/** The background color */
		BG, /** The foreground color */
		FG,
	}

	/**
	 * @param l
	 *            Whether foreground or background colors are requested.
	 * @return The possible colors of the walls.
	 */
	public List<Color> getWalls(Layer l);

	/**
	 * @param l
	 *            Whether foreground or background colors are requested.
	 * @return The possible colors of empty (walkable) cells.
	 */
	public List<Color> getEmpty(Layer l);

	/**
	 * @return The colors of walls lit by torches.
	 */
	public List<Color> getLitWallsFG();

	public Color[] getLighting(int i);

	/**
	 * A basic implementation of {@link IGridColors}.
	 * 
	 * @author Clément Hurlin
	 */
	public static class Impl implements IGridColors {

		protected final ImmutableList<Color> wallsFG;
		protected final ImmutableList<Color> wallsBG;
		protected final ImmutableList<Color> emptyFG;
		protected final ImmutableList<Color> emptyBG;
		protected final ImmutableList<Color> litWallsFG;

		protected final ImmutableList<Color[]> lighting;

		/**
		 * @param wallsFG
		 *            The foreground colors of walls.
		 * @param wallsBG
		 *            The background colors of walls.
		 * @param emptyFG
		 *            The foreground colors of empty, walkable cells.
		 * @param emptyBG
		 *            The background colors of empty, walkable cells.
		 * @param litWallsFG
		 */
		public Impl(Iterable<? extends Color> wallsFG, Iterable<? extends Color> wallsBG,
				Iterable<Color> emptyFG, Iterable<? extends Color> emptyBG,
				Iterable<? extends Color> litWallsFG, Iterable<Color[]> lighting) {
			this.wallsFG = ImmutableList.copyOf(wallsFG);
			this.wallsBG = ImmutableList.copyOf(wallsBG);
			this.emptyFG = ImmutableList.copyOf(emptyFG);
			this.emptyBG = ImmutableList.copyOf(emptyBG);
			this.litWallsFG = ImmutableList.copyOf(litWallsFG);
			this.lighting = ImmutableList.copyOf(lighting);
		}

		@Override
		public List<Color> getWalls(Layer l) {
			switch (l) {
			case BG:
				return wallsBG;
			case FG:
				return wallsFG;
			}
			throw new IllegalStateException("Unexhaustive match on " + l);
		}

		@Override
		public List<Color> getEmpty(Layer l) {
			switch (l) {
			case BG:
				return emptyBG;
			case FG:
				return emptyFG;
			}
			throw new IllegalStateException("Unexhaustive match on " + l);
		}

		@Override
		public List<Color> getLitWallsFG() {
			return litWallsFG;
		}

		@Override
		public Color[] getLighting(int i) {
			final int sz = lighting.size();
			return lighting.get(i % sz);
		}
	}
}
