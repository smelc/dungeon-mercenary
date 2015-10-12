package com.hgames.shared.color;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.panel.IColoredString;
import squidpony.squidmath.RNG;

import com.hgames.shared.SquidLibCandidate;
import com.hgames.shared.Utils;
import com.hgames.shared.grid.IGridColors;
import com.hgames.shared.grid.IGridColors.Layer;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IGridElement;
import com.hgames.shared.gridelement.IInanimateElement;

/**
 * Type to be moved in squidlib (keeping only the first three methods in this
 * interface).
 * 
 * @author Clément Hurlin
 */
@SquidLibCandidate
public interface IColorCenter<T extends IColor> {

	public T getColor(IColorProvider icp);

	public IGridColors<T> getGridColors();

	/**
	 * Method that should be called before the first usage, and to change the
	 * theme later on.
	 * 
	 * @param igcb
	 */
	public void setGridColors(IGridColors.Builder igcb);

	public IColoredString<T> translate(IColoredString<? extends IColor> cs);

	/**
	 * @param c
	 * @return The color corresponding to {@code c}.
	 */
	public T get(IColor c);

	/**
	 * @param red
	 * @param green
	 * @param blue
	 * @param opacity
	 * @return A possibly transparent color.
	 */
	public T get(int red, int green, int blue, int opacity);

	/**
	 * @param red
	 * @param green
	 * @param blue
	 * @return An opaque color.
	 */
	public T get(int red, int green, int blue);

	public T getWhite();

	public T getBlack();

	public T getTransparent();

	/**
	 * @param rng
	 * @param alpha
	 * @return A random color, except for the alpha component.
	 */
	public T getRandom(RNG rng, int alpha);

	/**
	 * @param color
	 * @param fading
	 * @return {@code null} if {@code color} is {@code null}.
	 */
	public @Nullable T blackify(@Nullable T color, int fading);

	public abstract T create(int red, int green, int blue, int transparent);

	/**
	 * A skeletal implementation of {@link IColorCenter}. That's the type we
	 * depend on.
	 * 
	 * @author Clément Hurlin
	 * 
	 * @param <T>
	 */
	public static abstract class Skeleton<T extends IColor> implements IColorCenter<T> {

		protected @Nullable IGridColors<T> gridColors;

		protected final T item;
		protected final T leader;

		protected final T goblin;
		protected final T goblinLeader;
		protected final T kobold;
		protected final T rat;
		protected final T ratLeader;

		private final IdentityHashMap<Integer, T> cache = new IdentityHashMap<Integer, T>(256);

		protected Skeleton() {
			item = get(255, 246, 0);
			leader = get(163, 0, 0);

			goblin = get(64, 202, 0);
			goblinLeader = leader;
			kobold = get(126, 85, 39);
			rat = getUniformNoAlpha(115);
			ratLeader = getUniformNoAlpha(76);
		}

		@Override
		public T getColor(IColorProvider icp) {
			switch (icp.getColorProviderKind()) {
			case BLOOD_SPATTER:
				final IBloodSpatterColorProvider bscp = (IBloodSpatterColorProvider) icp.toIColorProvider();
				int level = bscp.getBloodSpatterLevel();
				if (level == 0)
					return getWhite();
				else {
					assert level <= 10 : "blood spatter should be in [0,10]";
					if (10 < level)
						level = 10;
					/* Looks good too */
					return get(level * 20, 0, 0);
					// return get(255, 0, 0, level * 20);
				}
			case GRID_ELEMENT:
				final IGridElement ge = (IGridElement) icp.toIColorProvider();
				switch (ge.getKind()) {
				case ANIMATE:
					final IAnimateElement ae = (IAnimateElement) ge;
					return getColorAE(ae);
				case INANIMATE:
					final IInanimateElement ie = (IInanimateElement) ge;
					if (gridColors == null)
						throw new IllegalStateException("The color center doesn't know the current level!");
					return gridColors.getWalls(Layer.FG).get(ie.getForegroundColor());
				}
				throw Utils.newUnmatchedISE(ge.getKind());
			case ITEM:
				return item;
			case TORCH:
				return get(255, 0, 0);
			}
			throw Utils.newUnmatchedISE(icp.getColorProviderKind());
		}

		@Override
		public IGridColors<T> getGridColors() {
			return gridColors;
		}

		@Override
		public void setGridColors(IGridColors.Builder igc) {
			this.gridColors = new IGridColors.Impl<T>(copyOf(igc.wallsFG), copyOf(igc.wallsBG),
					copyOf(igc.empty), copyOf2(igc.lighting));
		}

		@Override
		public IColoredString<T> translate(IColoredString<? extends IColor> cs) {
			final IColoredString<T> result = new IColoredString.Impl<T>();
			for (IColoredString.Bucket<? extends IColor> fragment : cs) {
				final IColor fcolor = fragment.getColor();
				result.append(fragment.getText(), fcolor == null ? null : get(fcolor));
			}
			return result;
		}

		@Override
		public T get(IColor c) {
			return get(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha());
		}

		@Override
		public T get(int red, int green, int blue, int opacity) {
			final Integer value = getUniqueIdentifier(red, green, blue, opacity);
			T t = cache.get(value);
			if (t == null) {
				/* Miss */
				t = create(red, green, blue, opacity);
				cache.put(value, t);
			}
			return t;
		}

		@Override
		public T get(int red, int green, int blue) {
			return get(red, green, blue, 255);
		}

		@Override
		public T getWhite() {
			return get(255, 255, 255, 255);
		}

		@Override
		public T getBlack() {
			return get(0, 0, 0, 255);
		}

		@Override
		public T getTransparent() {
			return get(0, 0, 0, 0);
		}

		@Override
		public T getRandom(RNG rng, int alpha) {
			return get(rng.nextInt(256), rng.nextInt(256), rng.nextInt(256), alpha);
		}

		@Override
		public @Nullable T blackify(@Nullable T color, int fading) {
			if (color == null)
				return null;
			else {
				int decrease = fading;
				decrease = Math.min(fading, color.getRed());
				decrease = Math.min(fading, color.getBlue());
				decrease = Math.min(fading, color.getGreen());
				return addAllExceptAlpha(color, -decrease);
			}
		}

		/**
		 * @param c
		 * @param i
		 * @return Add {@code i} to all components of {@code c}. The resulting
		 *         color MUST be valid.
		 * @throws IllegalArgumentException
		 *             If a component of the result would exceed 255.
		 */
		protected T addAllExceptAlpha(T c, int i) {
			return get(c.getRed() + i, c.getGreen() + i, c.getBlue() + i);
		}

		protected T getUniformNoAlpha(int i) {
			return get(i, i, i);
		}

		private T getColorAE(IAnimateElement ae) {
			switch (ae.getMonsterKind()) {
			case GOBLIN:
				return goblin;
			case GOBLIN_LEADER:
				return goblinLeader;
			case KOBOLD:
				return kobold;
			case PLAYER:
				return getWhite();
			case RAT:
				return rat;
			case RAT_LEADER:
				return ratLeader;
			}
			throw Utils.newUnmatchedISE(ae.getMonsterKind());
		}

		private int getUniqueIdentifier(int r, int g, int b, int a) {
			return ((a & 0xFF) << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | ((b & 0xFF) << 0);
		}

		private List<T> copyOf(Iterable<? extends IColor> it) {
			final List<T> l = new ArrayList<>(Utils.guessSize(it));
			for (IColor c : it)
				l.add(create(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha()));
			return Collections.unmodifiableList(l);
		}

		private List<List<T>> copyOf2(List<List<IColor>> l) {
			final List<List<T>> result = new ArrayList<List<T>>(l.size());
			for (List<IColor> inl : l)
				result.add(copyOf(inl));
			return Collections.unmodifiableList(result);
		}

	}
}
