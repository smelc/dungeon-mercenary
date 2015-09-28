package com.hgames.shared.panel;

import squidpony.ISquidPanel;

/**
 * A panel that forwards to another panel, but offsetting all coordinates, to
 * simulate a panel at another location.
 * 
 * @author Clément Hurlin
 * @param <T>
 */
public class PanelAtOffset<T> implements ISquidPanel<T> {

	protected final int xoffset;
	protected final int yoffset;

	protected final ISquidPanel<T> backer;

	protected final int width;
	protected final int height;

	public PanelAtOffset(int xoffset, int yoffset, ISquidPanel<T> backer, int width, int height) {
		if (xoffset < 0 || yoffset < 0)
			throw new IllegalStateException();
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

	public void fillBG(T margin, T inside) {
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				if (x == 0 || y == 0 || x == width - 1 || y == height - 1)
					put(x, y, margin);
				else
					put(x, y, inside);
			}
		}
	}

	@Override
	public void put(int x, int y, char c) {
		backer.put(x + xoffset, y + yoffset, c);
	}

	@Override
	public void put(int x, int y, T color) {
		backer.put(x + xoffset, y + yoffset, color);
	}

	@Override
	public void put(int x, int y, String string, T foreground) {
		backer.put(x + xoffset, y + yoffset, string, foreground);
	}

	@Override
	public void put(int x, int y, char c, T color) {
		backer.put(x + xoffset, y + yoffset, c, color);
	}

	@Override
	public void put(char[][] foregrounds, T[][] colors) {
		throw new IllegalStateException("Instance of " + getClass().getName() + "doesn't support batch puts");
	}

	@Override
	public void clear(int x, int y) {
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

}
