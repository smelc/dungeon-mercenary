package com.hgames.shared.opensource.grid;

import java.util.List;

import com.google.common.collect.ImmutableList;

import squidpony.SColor;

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
		BG,
		/** The foreground color */
		FG,
	}

	/**
	 * @param l
	 *            Whether foreground or background colors are requested.
	 * @return The possible colors of the walls.
	 */
	public List<SColor> getWalls(Layer l);

	/**
	 * @param l
	 *            Whether foreground or background colors are requested.
	 * @return The possible colors of empty (walkable) cells.
	 */
	public List<SColor> getEmpty(Layer l);

	/**
	 * A basic implementation of {@link IGridColors}.
	 * 
	 * @author Clément Hurlin
	 */
	public static class Impl implements IGridColors {

		protected final ImmutableList<SColor> wallsFG;
		protected final ImmutableList<SColor> wallsBG;
		protected final ImmutableList<SColor> emptyFG;
		protected final ImmutableList<SColor> emptyBG;

		/**
		 * @param wallsFG
		 *            The foreground colors of walls.
		 * @param wallsBG
		 *            The background colors of walls.
		 * @param emptyFG
		 *            The foreground colors of empty, walkable cells.
		 * @param emptyBG
		 *            The background colors of empty, walkable cells.
		 */
		public Impl(Iterable<? extends SColor> wallsFG, Iterable<? extends SColor> wallsBG,
				Iterable<SColor> emptyFG, Iterable<? extends SColor> emptyBG) {
			this.wallsFG = ImmutableList.copyOf(wallsFG);
			this.wallsBG = ImmutableList.copyOf(wallsBG);
			this.emptyFG = ImmutableList.copyOf(emptyFG);
			this.emptyBG = ImmutableList.copyOf(emptyBG);
		}

		@Override
		public List<SColor> getWalls(Layer l) {
			switch (l) {
			case BG:
				return wallsBG;
			case FG:
				return wallsFG;
			}
			throw new IllegalStateException("Unexhaustive match on " + l);
		}

		@Override
		public List<SColor> getEmpty(Layer l) {
			switch (l) {
			case BG:
				return emptyBG;
			case FG:
				return emptyFG;
			}
			throw new IllegalStateException("Unexhaustive match on " + l);
		}

	}
}
