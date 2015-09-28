package com.hgames.shared.grid;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IColorCenter;

/**
 * The colors within a grid.
 * 
 * @author Clément Hurlin
 * 
 * @param <C>
 *            The type of colors. Should very likely be a subtype {@link IColor}
 *            , but this class does not need to know it.
 */
public interface IGridColors<C> {

	/**
	 * The layer of the color, either the background or the foreground.
	 * 
	 * @author Clément Hurlin
	 */
	/* TODO extract me */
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

	/**
	 * A basic implementation of {@link IGridColors}.
	 * 
	 * @author Clément Hurlin
	 */
	public static class Impl<C> implements IGridColors<C> {

		protected final List<C> wallsFG;
		protected final List<C> wallsBG;
		protected final List<C> empty;

		protected final List<List<C>> lighting;

		/**
		 * @param wallsFG
		 *            The foreground colors of walls.
		 * @param wallsBG
		 *            The background colors of walls.
		 * @param empty
		 *            The foreground colors of empty, walkable cells.
		 */
		public Impl(List<C> wallsFG, List<C> wallsBG, List<C> empty, List<List<C>> lighting) {
			this.wallsFG = wallsFG;
			this.wallsBG = wallsBG;
			this.empty = empty;
			this.lighting = lighting;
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
	}

	/**
	 * @author Clément Hurlin
	 */
	/* TODO RENAME ME */
	public static class LightBuilder {

		public Collection<IColor> wallsFG;
		public Collection<IColor> wallsBG;
		public Collection<IColor> empty;
		public List<List<IColor>> lighting;

		/**
		 * A fresh empty builder.
		 */
		public LightBuilder() {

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

	/**
	 * @author Clément Hurlin
	 */
	@Deprecated
	public static abstract class Builder<T> {

		public Collection<IColor> wallsFG;
		public Collection<IColor> wallsBG;
		public Collection<IColor> empty;
		public List<List<IColor>> lighting;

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

		public IGridColors<T> build() {
			if (wallsFG == null)
				throw new IllegalStateException("Walls FG must be set");
			if (wallsBG == null)
				throw new IllegalStateException("Walls BG must be set");
			if (empty == null)
				throw new IllegalStateException("colors of empty cells must be set");
			if (lighting == null)
				throw new IllegalStateException("colors of lighting must be set");
			return new IGridColors.Impl<T>(copyOf(wallsFG), copyOf(wallsBG), copyOf(empty), copyOf2(lighting));
		}

		protected abstract T toConcreteColor(IColor c);

		protected int guess(Iterable<?> it) {
			if (it instanceof Collection)
				return ((Collection<?>) it).size();
			else
				return 8;
		}

		private List<T> copyOf(Iterable<? extends IColor> it) {
			final List<T> l = new ArrayList<>(guess(it));
			for (IColor c : it)
				l.add(toConcreteColor(c));
			return Collections.unmodifiableList(l);
		}

		private List<List<T>> copyOf2(List<List<IColor>> l) {
			final List<List<T>> result = new ArrayList<List<T>>(l.size());
			for (List<IColor> inl : l)
				result.add(copyOf(inl));
			return Collections.unmodifiableList(result);
		}
	}

	/**
	 * A concrete builder.
	 * 
	 * @author Clément Hurlin
	 */
	@Deprecated
	public static class ConcreteBuilder<T extends IColor> extends Builder<T> {

		protected final IColorCenter<T> icc;

		public ConcreteBuilder(IColorCenter<T> icc) {
			this.icc = icc;
		}

		@Override
		protected T toConcreteColor(IColor c) {
			return icc.create(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha());
		}

	}
}
