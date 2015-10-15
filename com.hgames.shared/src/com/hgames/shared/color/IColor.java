package com.hgames.shared.color;

/**
 * An interface for colors that know how to represent themselves in the 0
 * (inclusive) 256 (exclusive) range.
 * 
 * @author Clément Hurlin
 */
public interface IColor {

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
	 * @author Clément Hurlin
	 */
	public static class Impl implements IColor {

		protected final int red;
		protected final int green;
		protected final int blue;
		protected final int alpha;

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

		public static IColor setAlpha(IColor c, int alpha) {
			return new Impl(c.getRed(), c.getGreen(), c.getBlue(), alpha);
		}

		public static IColor addAlpha(IColor c, int alpha) {
			return new Impl(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha() + alpha);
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
}
