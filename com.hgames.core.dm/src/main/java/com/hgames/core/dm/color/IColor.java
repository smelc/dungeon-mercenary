package com.hgames.core.dm.color;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import squidpony.squidmath.RNG;

/**
 * An interface for colors that know how to represent themselves in the 0
 * (inclusive) 256 (exclusive) range.
 * 
 * @author smelC
 */
public interface IColor extends Serializable {

	/**
	 * @return The red component.
	 */
	public int getRed();

	/**
	 * @return The green component.
	 */
	public int getGreen();

	/**
	 * @return The blue component.
	 */
	public int getBlue();

	/**
	 * @return The transparency component.
	 */
	public int getAlpha();

	/**
	 * An implementation of {@link IColor}. Should not be used when an
	 * implementation from the UI toolkit is available.
	 * 
	 * @author smelC
	 */
	public static final class Impl implements IColor {

		protected final int red;
		protected final int green;
		protected final int blue;
		protected final int alpha;

		private static final long serialVersionUID = 6831015499731312699L;

		public static final IColor BLACK = new IColor.Impl(0, 0, 0);
		public static final IColor RED = new IColor.Impl(255, 0, 0);
		public static final IColor GREEN = new IColor.Impl(0, 255, 0);
		public static final IColor BLUE = new IColor.Impl(0, 0, 255);
		public static final IColor WHITE = new IColor.Impl(255, 255, 255);

		public static final IColor MESSAGES_REDISH = new IColor.Impl(207, 56, 56);

		/**
		 * An opaque color.
		 * 
		 * @param red
		 * @param green
		 * @param blue
		 */
		public Impl(int red, int green, int blue) {
			this(red, green, blue, 255);
		}

		/**
		 * @param red
		 * @param green
		 * @param blue
		 * @param alpha
		 */
		public Impl(int red, int green, int blue, int alpha) {
			this.red = red;
			this.green = green;
			this.blue = blue;
			this.alpha = alpha;
		}

		public Impl(IColor other) {
			this(other.getRed(), other.getGreen(), other.getBlue(), other.getAlpha());
		}

		public static IColor newUniformOpaque(int i) {
			return new Impl(i, i, i, 255);
		}

		public static IColor setAlpha(IColor c, int alpha) {
			return new Impl(c.getRed(), c.getGreen(), c.getBlue(), alpha);
		}

		public static IColor addAlpha(IColor c, int alpha) {
			return new Impl(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha() + alpha);
		}

		public static/* @Nullable */IColor blackify(/* @Nullable */ IColor color, int amount) {
			if (color == null)
				return null;
			else {
				int decrease = amount;
				final int r = color.getRed();
				final int g = color.getGreen();
				final int b = color.getBlue();
				decrease = Math.min(decrease, r);
				decrease = Math.min(decrease, g);
				decrease = Math.min(decrease, b);
				assert 0 <= r - decrease;
				assert 0 <= g - decrease;
				assert 0 <= b - decrease;
				return new Impl(r - decrease, g - decrease, b - decrease, color.getAlpha());
			}
		}

		public static IColor whiteify(IColor color, int amount) {
			if (color == null)
				return null;
			else {
				int increase = amount;
				final int r = color.getRed();
				final int g = color.getGreen();
				final int b = color.getBlue();
				increase = Math.min(255 - r, amount);
				increase = Math.min(increase, Math.min(255 - g, amount));
				increase = Math.min(increase, Math.min(255 - b, amount));
				assert r + increase < 256;
				assert g + increase < 256;
				assert b + increase < 256;
				return new IColor.Impl(r + increase, g + increase, b + increase);
			}
		}

		public static ArrayList<IColor> whiteify(Collection<? extends IColor> cs, int amount) {
			final ArrayList<IColor> result = new ArrayList<IColor>(cs.size());
			for (IColor c : cs)
				result.add(whiteify(c, amount));
			return result;
		}

		public static/* @Nullable */IColor meanToWhite(IColor c, boolean changeAlpha) {
			return new IColor.Impl((255 + c.getRed()) / 2, (255 + c.getGreen()) / 2, (255 + c.getBlue()) / 2,
					changeAlpha ? (255 + c.getAlpha()) / 2 : c.getAlpha());
		}

		public static/* @Nullable */IColor mean(/* @Nullable */ IColor... cs) {
			if (cs == null)
				return null;

			int nb = 0;

			int rs = 0;
			int gs = 0;
			int bs = 0;
			int as = 0;

			for (IColor c : cs) {
				if (c != null) {
					rs += c.getRed();
					gs += c.getGreen();
					bs += c.getBlue();
					as += c.getAlpha();
					nb++;
				}
			}

			return nb == 0 ? null : new IColor.Impl(rs / nb, gs / nb, bs / nb, as / nb);
		}

		public static/* @Nullable */IColor mean(/* @Nullable */ List<? extends IColor> colors) {
			if (colors == null)
				return null;

			int nb = 0;

			int rs = 0;
			int gs = 0;
			int bs = 0;
			int as = 0;

			final int bound = colors.size();
			for (int i = 0; i < bound; i++) {
				final IColor c = colors.get(i);
				if (c != null) {
					rs += c.getRed();
					gs += c.getGreen();
					bs += c.getBlue();
					as += c.getAlpha();
					nb++;
				}
			}

			return nb == 0 ? null : new IColor.Impl(rs / nb, gs / nb, bs / nb, as / nb);
		}

		public static IColor weightedMean(/* @Nullable */ IColor l, int lweight, /* @Nullable */ IColor r,
				int rweight) {
			if (l == null)
				return r;
			if (r == null)
				return l;
			final int sum = lweight + rweight;
			final int red = ((l.getRed() * lweight) + (r.getRed() * rweight)) / sum;
			final int green = ((l.getGreen() * lweight) + (r.getGreen() * rweight)) / sum;
			final int blue = ((l.getBlue() * lweight) + (r.getBlue() * rweight)) / sum;
			final int alpha = ((l.getAlpha() * lweight) + (r.getAlpha() * rweight)) / sum;
			return new Impl(red, green, blue, alpha);
		}

		public static IColor clampedAddition(IColor c, int r, int g, int b, int alpha) {
			return new IColor.Impl(clampComponent(c.getRed() + r), clampComponent(c.getGreen() + g),
					clampComponent(c.getBlue() + b), clampComponent(c.getAlpha() + alpha));
		}

		public static int clampComponent(int i) {
			if (i < 0)
				return 0;
			else if (255 < i)
				return 255;
			else
				return i;
		}

		public static IColor[] gradient(IColor start, IColor end, int nb) {
			final IColor[] result = new IColor[nb];
			result[0] = start;
			final int rdiff = (end.getRed() - start.getRed()) / (nb - 2);
			final int gdiff = (end.getGreen() - start.getGreen()) / (nb - 2);
			final int bdiff = (end.getBlue() - start.getBlue()) / (nb - 2);
			final int adiff = (end.getAlpha() - start.getAlpha()) / (nb - 2);
			for (int i = 1; i < nb - 1; i++)
				result[i] = clampedAddition(result[i - 1], rdiff, gdiff, bdiff, adiff);
			result[nb - 1] = end;
			return result;
		}

		@Override
		public int getRed() {
			return red;
		}

		@Override
		public int getGreen() {
			return green;
		}

		@Override
		public int getBlue() {
			return blue;
		}

		@Override
		public int getAlpha() {
			return alpha;
		}

		@Override
		public String toString() {
			final StringBuilder result = new StringBuilder();
			result.append(red);
			result.append(',');
			result.append(green);
			result.append(',');
			result.append(blue);
			if (0 < alpha) {
				result.append(',');
				result.append(alpha);
			}
			return result.toString();
		}

	}

	/**
	 * @author smelC
	 */
	public static final class MutableIColor implements IColor {

		private int red;
		private int green;
		private int blue;
		private int alpha;

		private static final long serialVersionUID = -8227613524523514863L;

		private MutableIColor(int red, int green, int blue, int alpha) {
			this.red = IColor.Impl.clampComponent(red);
			this.green = IColor.Impl.clampComponent(green);
			this.blue = IColor.Impl.clampComponent(blue);
			this.alpha = IColor.Impl.clampComponent(alpha);
		}

		public static MutableIColor create() {
			return new MutableIColor(0, 0, 0, 0);
		}

		public static MutableIColor create(IColor other) {
			return new MutableIColor(other.getRed(), other.getGreen(), other.getBlue(), other.getAlpha());
		}

		public void clear() {
			this.red = 0;
			this.green = 0;
			this.blue = 0;
			this.alpha = 0;
		}

		public void set(int red, int green, int blue, int alpha) {
			this.red = IColor.Impl.clampComponent(red);
			this.green = IColor.Impl.clampComponent(green);
			this.blue = IColor.Impl.clampComponent(blue);
			this.alpha = IColor.Impl.clampComponent(alpha);
		}

		public void set(int red, int green, int blue) {
			set(red, green, alpha, 255);
		}

		public void copy(IColor other) {
			set(other.getRed(), other.getGreen(), other.getBlue(), other.getAlpha());
		}

		public void vary(RNG rng, int max, boolean varyAlpha) {
			final int maxpp = max + 1;
			red = IColor.Impl.clampComponent(red + ((rng.nextBoolean() ? 1 : -1) * rng.nextInt(maxpp)));
			green = IColor.Impl.clampComponent(green + ((rng.nextBoolean() ? 1 : -1) * rng.nextInt(maxpp)));
			blue = IColor.Impl.clampComponent(blue + ((rng.nextBoolean() ? 1 : -1) * rng.nextInt(maxpp)));
			if (varyAlpha)
				alpha = IColor.Impl
						.clampComponent(alpha + ((rng.nextBoolean() ? 1 : -1) * rng.nextInt(maxpp)));
		}

		public boolean is(int red, int green, int blue, int alpha) {
			if (this.red != red)
				return false;
			if (this.green != green)
				return false;
			if (this.blue != blue)
				return false;
			if (this.alpha != alpha)
				return false;
			return true;
		}

		@Override
		public int getRed() {
			return red;
		}

		@Override
		public int getGreen() {
			return green;
		}

		@Override
		public int getBlue() {
			return blue;
		}

		@Override
		public int getAlpha() {
			return alpha;
		}

		// FIXME CH Write a warning message in writeObject
	}
}
