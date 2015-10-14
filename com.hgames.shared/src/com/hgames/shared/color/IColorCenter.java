package com.hgames.shared.color;

import java.util.IdentityHashMap;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.panel.IColoredString;
import squidpony.squidmath.RNG;

import com.hgames.shared.SquidLibCandidate;

/**
 * How to manage the distinction between {@link IColor} (to which you can depend
 * freely on) and the concrete type of colors ({@code T}). In addition, this
 * class caches colors, to reduce memory consumption. Using {@link Skeleton},
 * you'll get an almost ready-to-use instance, where only one method is left to
 * implement.
 * 
 * <p>
 * This interface will help limiting the dependency on gdx's color in your game
 * logic.
 * </p>
 * 
 * @author smelc
 * 
 * @param <T>
 *            The concrete type of colors
 */
@SquidLibCandidate
public interface IColorCenter<T extends IColor> {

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
	 * @author smelc
	 * 
	 * @param <T>
	 */
	public static abstract class Skeleton<T extends IColor> implements IColorCenter<T> {

		protected final IdentityHashMap<Integer, T> cache = new IdentityHashMap<Integer, T>(256);

		protected Skeleton() {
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

		private int getUniqueIdentifier(int r, int g, int b, int a) {
			return ((a & 0xFF) << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | ((b & 0xFF) << 0);
		}

	}
}
