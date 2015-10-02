package com.hgames.shared.panel;

import java.util.List;

import squidpony.annotation.Beta;
import squidpony.panel.IColoredString;
import squidpony.panel.ICombinedPanel;
import squidpony.panel.ISquidPanel;

import com.hgames.shared.SquidLibCandidate;

/**
 * A combined panel, at some offset.
 * 
 * @author Clément Hurlin
 */
@Beta
@SquidLibCandidate
public class CombinedPanelAtOffset<T> implements ICombinedPanel<T> {

	protected final int xoffset;
	protected final int yoffset;

	protected final ICombinedPanel<T> backer;

	protected final int width;
	protected final int height;

	public CombinedPanelAtOffset(int xoffset, int yoffset, ICombinedPanel<T> backer, int width, int height) {
		if (xoffset < 0 || yoffset < 0)
			throw new IllegalStateException("Offsets should not be negative");
		this.xoffset = xoffset;
		this.yoffset = yoffset;
		this.backer = backer;

		// if (backer.gridWidth() <= xoffset + width)
		// throw new IllegalStateException("Offseted panel is too wide");
		// if (backer.gridHeight() <= yoffset + height)
		// throw new IllegalStateException("Offseted panel is too high");

		this.width = width;
		this.height = height;
	}

	@Override
	public void putFG(int x, int y, char c) {
		checkCoord(x, y);
		backer.putFG(x + xoffset, y + yoffset, c);
	}

	@Override
	public void putFG(int x, int y, char c, T color) {
		checkCoord(x, y);
		backer.putFG(x + xoffset, y + yoffset, c, color);
	}

	@Override
	public void putFG(int x, int y, String string, T color) {
		checkCoord(x, y);
		checkCoord(x + string.length(), y);
		backer.putFG(x + xoffset, y + yoffset, string, color);
	}

	@Override
	public void putFG(int x, int y, IColoredString<? extends T> cs) {
		checkCoord(x, y);
		checkCoord(x + cs.length(), y);
		backer.putFG(x + xoffset, y + yoffset, cs);
	}

	@Override
	public void putBG(int x, int y, T color) {
		checkCoord(x, y);
		backer.putBG(x + xoffset, y + yoffset, color);
	}

	@Override
	public void fillBG(T margin, T inside) {
		final int xbound = xoffset + width;
		final int ybound = yoffset + height;
		for (int x = xoffset; x < xbound; x++) {
			for (int y = yoffset; y < ybound; y++) {
				if (x == xoffset || y == yoffset || x == xbound - 1 || y == ybound - 1)
					/*
					 * Calling putBG directly is invalid, because it checks
					 * coordinates
					 */
					backer.putBG(x, y, margin);
				else
					/*
					 * Calling putBG directly is invalid, because it checks
					 * coordinates
					 */
					backer.putBG(x, y, inside);
			}
		}
	}

	@Override
	public void refresh() {
		backer.refresh();
	}

	@Override
	public List<ISquidPanel<?>> getBackers() {
		return backer.getBackers();
	}

	protected void checkCoord(int x, int y) {
		if (width <= x)
			throw new IllegalStateException("Writing at " + x + " in panel of width " + width);
		if (height <= y)
			throw new IllegalStateException("Writing at " + y + " in panel of height " + height);
	}
}
