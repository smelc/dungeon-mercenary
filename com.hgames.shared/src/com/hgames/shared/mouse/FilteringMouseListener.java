package com.hgames.shared.mouse;

/**
 * A mouse listener that delegates to an {@link IMouseListener} if the clicks
 * are within the delegate's region.
 * 
 * @author Clément Hurlin
 */
public class FilteringMouseListener implements IMouseListener {

	/** The x-offset, that makes sense within [0, width) */
	protected final int xoffset;
	/** The x-offset, that makes sense within [0, height) */
	protected final int yoffset;

	protected final int width;
	protected final int height;

	protected final IMouseListener delegate;

	/**
	 * @param xoffset
	 *            The x-coordinate at which {@code this} starts forwarding.
	 * @param yoffset
	 *            The y-coordinate at which {@code this} starts forwarding.
	 * @param width
	 *            The width that {@code this} covers.
	 * @param height
	 *            The height that {@code this} covers.
	 * @param delegate
	 *            The panel delegated to (for events within
	 *            {@code [xoffset, xoffset+delegate.width()} and
	 *            {@code [yoffset, yoffset+delegate.height()}).
	 * @throws IllegalStateException
	 *             If {@code delegate} is an instance of
	 *             {@link FilteringMouseListener}.
	 */
	public FilteringMouseListener(int xoffset, int yoffset, int width, int height, IMouseListener delegate) {
		if (xoffset < 0)
			throw new IllegalStateException("Offset cannot be negative");
		this.xoffset = xoffset;
		if (yoffset < 0)
			throw new IllegalStateException("Offset cannot be negative");
		this.yoffset = yoffset;
		if (delegate instanceof FilteringMouseListener)
			throw new IllegalStateException("Chaining instances of " + getClass() + " is forbidden");

		this.width = width;
		this.height = height;

		this.delegate = delegate;

		if (width <= xoffset + delegate.width())
			throw new IllegalStateException("Cannot build an offseted mouse listener with an xoffset "
					+ xoffset + " and a width of " + delegate.width() + " in panel of width " + width);

		if (height <= yoffset + delegate.height())
			throw new IllegalStateException("Cannot build an offseted mouse listener with an yoffset "
					+ yoffset + " and a height of " + delegate.height() + " in panel of height " + height);
	}

	@Override
	public void hovered(int x, int y) {
		checkCoord(x, y);

		if (inDelegate(x, y))
			delegate.hovered(x - xoffset, y - yoffset);
	}

	@Override
	public void clicked(int x, int y) {
		checkCoord(x, y);

		if (inDelegate(x, y))
			delegate.clicked(x - xoffset, y - yoffset);
	}

	public int xOffset() {
		return xoffset;
	}

	public int yOffset() {
		return yoffset;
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
		delegate.setListening(b);
	}

	protected void checkCoord(int x, int y) {
		if (x < 0)
			throw new IllegalStateException("Seeing a negative x-coordinate");
		if (y < 0)
			throw new IllegalStateException("Seeing a negative y-coordinate");
		if (width <= x)
			throw new IllegalStateException("Seeing x-coordinate " + x + " in panel of width " + width);
		if (height <= y)
			throw new IllegalStateException("Seeing y-coordinate " + y + " in panel of height " + height);

	}

	protected boolean inDelegate(int x, int y) {
		if (x < xoffset || xoffset + delegate.width() <= x)
			return false;
		if (y < yoffset || yoffset + delegate.height() <= y)
			return false;
		return true;
	}
}
