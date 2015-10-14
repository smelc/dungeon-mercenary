package com.hgames.shared.grid;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.hgames.shared.color.IColor;

/**
 * The colors within a level.
 * 
 * @author Clément Hurlin
 * 
 * @param <C>
 *            The type of colors. Should very likely be a subtype {@link IColor}
 *            , but this class does not need to know it.
 */
public interface ILevelColors<C> {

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
	public List<C> getWalls(Layer l);

	/**
	 * @return The possible background colors of empty (walkable) cells.
	 */
	public List<C> getEmptyBG();

	public List<C> getLighting(int i);

	public C getInventoryBG();

	public C getInventoryMargin();

	/**
	 * A basic implementation of {@link ILevelColors}.
	 * 
	 * @author Clément Hurlin
	 */
	public static class Impl<C> implements ILevelColors<C> {

		protected final List<C> wallsFG;
		protected final List<C> wallsBG;
		protected final List<C> empty;

		protected final List<List<C>> lighting;

		protected final C inventoryBG;
		protected final C inventoryMargin;

		/**
		 * @param wallsFG
		 *            The foreground colors of walls.
		 * @param wallsBG
		 *            The background colors of walls.
		 * @param empty
		 *            The foreground colors of empty, walkable cells.
		 * @param inventoryBG
		 *            The background of the inventory
		 * @param inventoryMargin
		 *            The margin of the inventory
		 */
		public Impl(List<C> wallsFG, List<C> wallsBG, List<C> empty, List<List<C>> lighting, C inventoryBG,
				C inventoryMargin) {
			this.wallsFG = wallsFG;
			this.wallsBG = wallsBG;
			this.empty = empty;
			this.lighting = lighting;
			this.inventoryBG = inventoryBG;
			this.inventoryMargin = inventoryMargin;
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
		public List<C> getLighting(int i) {
			final int sz = lighting.size();
			return lighting.get(i % sz);
		}

		@Override
		public C getInventoryBG() {
			return inventoryBG;
		}

		@Override
		public C getInventoryMargin() {
			return inventoryMargin;
		}

	}

	/**
	 * @author Clément Hurlin
	 */
	public static class Builder {

		public Collection<IColor> wallsFG;
		public Collection<IColor> wallsBG;
		public Collection<IColor> empty;
		public List<List<IColor>> lighting;

		/** The default: some pretty opaque grey */
		public IColor inventoryBG = new IColor.Impl(50, 50, 50, 217);

		/** The default: fully opaque strong grey */
		public IColor inventoryMargin = new IColor.Impl(30, 30, 30);

		/**
		 * A fresh empty builder.
		 */
		public Builder() {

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

		public void addLighting(List<IColor> cs) {
			if (lighting == null)
				lighting = new ArrayList<>();
			lighting.add(cs);
		}

		public void addLighting(IColor... cs) {
			if (cs.length == 0)
				return;
			if (lighting == null)
				lighting = new ArrayList<>();
			final List<IColor> l = new ArrayList<>(cs.length);
			for (IColor c : cs)
				l.add(c);
			lighting.add(l);
		}

		protected IColor build(int r, int g, int b) {
			return new IColor.Impl(r, g, b, 255);
		}

		private static final int start = 2;
		private static final int increase = 5;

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
