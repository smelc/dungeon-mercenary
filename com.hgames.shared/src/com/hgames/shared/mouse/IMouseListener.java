package com.hgames.shared.mouse;

/**
 * @author Clément Hurlin
 */
public interface IMouseListener {

	/**
	 * What to when location {@code (x, y)} is hovered on.
	 * 
	 * @param x
	 * @param y
	 */
	public void hovered(int x, int y);

	/**
	 * What to when location {@code (x, y)} is clicked.
	 * 
	 * @param x
	 * @param y
	 */
	public void clicked(int x, int y);

	/**
	 * @return The width of the grid that this listener covers.
	 */
	public int width();

	/**
	 * @return The height of the grid that this listener covers.
	 */
	public int height();

	/**
	 * Toggles this listener ON/OFF.
	 * 
	 * @param b
	 */
	public void setListening(boolean b);

	/**
	 * @author Clément Hurlin
	 */
	public static abstract class Impl implements IMouseListener {

		protected final int width;
		protected final int height;

		protected boolean listening = false;

		public Impl(int width, int height) {
			if (width < 0)
				throw new IllegalStateException("Width cannot be negative");
			this.width = width;
			if (height < 0)
				throw new IllegalStateException("Height cannot be negative");
			this.height = height;
			this.listening = false;
		}

		@Override
		public int width() {
			return width;
		}

		@Override
		public int height() {
			return height;
		}

		@Override
		public void setListening(boolean b) {
			this.listening = b;
		}

	}

}
