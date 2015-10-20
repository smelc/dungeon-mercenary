package com.hgames.shared.panel;

import squidpony.panel.IColoredString;
import squidpony.panel.ISquidPanel;

/**
 * A panel that forwards to another panel, but offsetting all coordinates, to
 * simulate a panel at a greater location. Useful to display (for example), the
 * inventory of the rogue, on top of the main map.
 * 
 * @author Clément Hurlin
 * 
 * @param <T>
 */
@Deprecated
public class PanelAtOffset<T> implements ISquidPanel<T> {

	protected final int xoffset;
	protected final int yoffset;

	protected final ISquidPanel<T> backer;

	protected final int width;
	protected final int height;

	/**
	 * @param xoffset
	 *            The x-offset from {@code backer}'s point of view.
	 * @param yoffset
	 *            The y-offset from {@code backer}'s point of view.
	 * @param backer
	 *            The panel delegated to.
	 * @param width
	 *            The virtual width of this panel. Clients of {@code this} are
	 *            only allowed to write in a {@code x} within the interval
	 *            {@code 0} (included) -> {@code width} (excluded).
	 * @param height
	 *            The virtual height of this panel. Clients of {@code this} are
	 *            only allowed to write in a {@code y} within the interval
	 *            {@code 0} (included) -> {@code height} (excluded).
	 */
	public PanelAtOffset(int xoffset, int yoffset, ISquidPanel<T> backer, int width, int height) {
		if (xoffset < 0 || yoffset < 0)
			throw new IllegalStateException("Offset should not be negative");
		this.xoffset = xoffset;
		this.yoffset = yoffset;
		this.backer = backer;

		if (backer.gridWidth() <= xoffset + width)
			throw new IllegalStateException("Offseted panel is too wide");
		if (backer.gridHeight() <= yoffset + height)
			throw new IllegalStateException("Offseted panel is too high");

		this.width = width;
		this.height = height;
	}

	@Override
	public void put(int x, int y, char c) {
		checkCoord(x, y);
		backer.put(x + xoffset, y + yoffset, c);
	}

	@Override
	public void put(int x, int y, T color) {
		checkCoord(x, y);
		backer.put(x + xoffset, y + yoffset, color);
	}

	@Override
	public void put(int x, int y, String string, T foreground) {
		checkCoord(x, y);
		checkCoord(x + string.length() - 1, y);
		backer.put(x + xoffset, y + yoffset, string, foreground);
	}

	@Override
	public void put(int x, int y, IColoredString<? extends T> cs) {
		checkCoord(x, y);
		checkCoord(x + cs.length() - 1, y);
		backer.put(x + xoffset, y + yoffset, cs);
	}

	@Override
	public void put(int x, int y, char c, T color) {
		checkCoord(x, y);
		backer.put(x + xoffset, y + yoffset, c, color);
	}

	@Override
	public void put(char[][] foregrounds, T[][] colors) {
		final int xbound = foregrounds.length;
		if (width < xbound)
			throw new IllegalStateException("Putting a line of length " + xbound + " in a panel of width "
					+ width);
		final int ybound = xbound == 0 ? 0 : foregrounds[0].length;
		if (height < ybound)
			throw new IllegalStateException("Putting a column of height " + ybound + " in a panel of height "
					+ height);

		for (int x = 0; x < xbound; x++) {
			for (int y = 0; y < ybound; y++)
				put(x, y, foregrounds[x][y], colors[x][y]);
		}
	}

	@Override
	public void clear(int x, int y) {
		checkCoord(x, y);
		backer.clear(x + xoffset, y + yoffset);
	}

	@Override
	public void refresh() {
		backer.refresh();
	}

	@Override
	public int gridWidth() {
		/* Should likely not be called */
		return backer.gridWidth();
	}

	@Override
	public int gridHeight() {
		/* Should likely not be called */
		return backer.gridHeight();
	}

	@Override
	public int cellWidth() {
		return backer.cellWidth();
	}

	@Override
	public int cellHeight() {
		return backer.cellHeight();
	}

	@Override
	public void setDefaultForeground(T color) {
		backer.setDefaultForeground(color);
	}

	@Override
	public T getDefaultForegroundColor() {
		return backer.getDefaultForegroundColor();
	}

	@Override
	public ISquidPanel<?> getBacker() {
		return backer.getBacker();
	}

	protected void checkCoord(int x, int y) {
		if (width <= x)
			throw new IllegalStateException("Writing at " + x + " in panel of width " + width);
		if (height <= y)
			throw new IllegalStateException("Writing at " + y + " in panel of height " + height);
	}

}
