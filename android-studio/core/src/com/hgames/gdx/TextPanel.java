package com.hgames.gdx;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.hgames.gdx.input.HInputListener;
import com.hgames.shared.IColoredStringProvider;
import com.hgames.shared.SizeManager;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;

import squidpony.panel.IColoredString;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.gui.gdx.GroupCombinedPanel;
import squidpony.squidmath.Coord;

/**
 * A panel that displays text, in a complex manner; because it can generate
 * multiple columns.
 * 
 * @author Clément Hurlin
 * 
 * @param <T>
 *            The type of colors
 */
public abstract class TextPanel<T extends Color, U extends IColoredStringProvider<T>>
		extends GroupCombinedPanel<T> {

	/** The margin at the left and the right, in number of pixels */
	protected int xmargin;

	/** The margin at the top and the bottom, in number of pixels */
	protected int ymargin;

	/** The margin between columns, in number of cells */
	/* Ignore for now, because it is 0 */
	protected final int betweenColumns = 0;

	/**
	 * The content given by the client. Must be set before calling
	 * {@link #draw(HColorCenter, SizeManager)}.
	 */
	protected final List<U> content;

	protected @Nullable List<List<U>> display;

	/**
	 * The width of displayed columns. Used to compute the relation between
	 * clicks/taps and items.
	 */
	protected @Nullable int[] columnsWidths;

	protected final int maxWidth;
	protected final int maxHeight;

	/** The width, in number of cells. Do not forget margins too. */
	protected int actualWidthInCells = -1;

	/** The height, in number of cells. Do not forget margins too. */
	protected int actualHeightInCells = -1;

	protected IColor marginColor = new IColor.Impl(30, 30, 30);

	/**
	 * @param maxWidth
	 *            The maximum width that this panel can take.
	 * @param maxHeight
	 *            The maximum height that this panel can take.
	 */
	public TextPanel(int maxWidth, int maxHeight, List<U> content) {
		this.maxWidth = maxWidth;
		this.maxHeight = maxHeight;
		this.content = content;
	}

	/**
	 * @param val
	 *            The margin to put, in pixels. This value will be used at the
	 *            left, the right, the bottom, and the top.
	 * @return {@code this}
	 */
	public TextPanel<T, U> setBorderSize(int val) {
		setBorderSize(val, true);
		setBorderSize(val, false);
		return this;
	}

	/**
	 * @param val
	 *            The margin to put, in pixels. This value will be used both at
	 *            the left and right, or bottom and top.
	 * @param x
	 *            Whether the horizontal margin is being set, or the vertical
	 *            margin.
	 */
	public TextPanel<T, U> setBorderSize(int val, boolean x) {
		if (val < 0)
			throw new IllegalStateException("Cannot set a negative border size");
		if (x)
			xmargin = val;
		else
			ymargin = val;
		return this;
	}

	/**
	 * Changes the color to use to draw margins.
	 * 
	 * @param c
	 * @return {@code this}
	 */
	public TextPanel<T, U> setMarginColor(IColor c) {
		this.marginColor = c;
		return this;
	}

	/**
	 * Draws {@code this} to screen. Beware that {@code this}' position (
	 * {@link Actor#setPosition(float, float)} must have been set already.
	 * 
	 * @param cc
	 * @param szm
	 */
	public void draw(HColorCenter<? extends Color> cc, SizeManager szm) {
		if (content == null)
			throw new IllegalStateException("Content must be set before finishing a TextPanel");

		/* This call assigns {@link #columnWidths} */
		displayText();

		displayMargins(cc, szm);

		addListener(new HInputListener.ForGroupCombinedPanel(this, new InputListener() {

			@Override
			public boolean touchDown(InputEvent ie, float screenX, float screenY, int pointer, int button) {
				/* For touchUp to be called */
				return true;
			}

			@Override
			public void touchUp(InputEvent ie, float x, float y, int pointer, int button) {
				/* Valid cast, because we're behind a HInputListener */
				final int cellX = (int) x;
				int i = 0;
				int next = columnsWidths[i];
				while (next < cellX && i < columnsWidths.length - 1) {
					next += columnsWidths[i + 1];
					i++;
				}
				if (i == columnsWidths.length)
					/* Not found */
					return;
				/* Now determine the y */
				final int cellY = ((int) y)
						- 1; /* FIXME CH the -1 should not be needed */

				/* The current index, in terms of #content */
				int cur = 0;
				int cidx = -1;
				for (int j = 0; j < display.size(); j++) {
					cidx++;
					final List<U> column = display.get(j);
					if (cidx == i) {
						/* The column */
						cur += cellY;
					} else {
						assert cidx < i;
						/* That's not the desired column */
						cur += column.size();
					}
				}

				if (0 <= cur && cur < content.size()) {
					selected(cur);
					return;
				} else
					return;
			}
		}));
	}

	/**
	 * @return The size of this panel, in number of cells. The X-coordinate is
	 *         guaranteed to be smaller than {@link #maxWidth}.
	 */
	public Coord getMarginLessSizeInCells() {
		computeActualSize();

		assert 0 <= actualWidthInCells && 0 <= actualHeightInCells;

		return Coord.get(actualWidthInCells, actualHeightInCells);
	}

	/**
	 * Callback done when the {@code i}-th item is selected/clicked on etc.
	 * 
	 * @param i
	 *            An index in the list given at creation time.
	 */
	protected abstract void selected(int i);

	/**
	 * @param width
	 * @param height
	 * @return A panel of the given size.
	 */
	protected abstract ISquidPanel<T> buildPanel(int width, int height);

	/**
	 * This method assigns its tentative display in {@link #display}.
	 * 
	 * @param n
	 * @return {@code null} if it doesn't fit and if it wouldn't fit in a larger
	 *         number of columns. This means {@code this} must be typeset with
	 *         {@code n-1}. {@code true} if it fits. {@code false} if it
	 *         doesn't, but maybe it would with {@code n+1}.
	 */
	protected Boolean fitsInNColumns(int n) {
		if (n <= 0)
			throw new IllegalStateException(String.format("Cannot typeset text panel with %d colums", n));

		display = buildDisplayForNColumns(n);

		int totalWidth = 0;

		boolean needScrolling = false;

		for (List<U> tent : display) {
			int localWidth = 0;
			for (U u : tent) {
				final IColoredString<?> cs = u.toColoredString();
				final int local = cs.length();
				if (localWidth < local) {
					localWidth = local;
				}
			}
			totalWidth += localWidth;
			needScrolling |= maxHeight < tent.size();
		}

		if (maxWidth < totalWidth)
			/* Text is too wide */
			return null;

		return needScrolling ? false : true;
	}

	protected List<List<U>> buildDisplayForNColumns(int n) {
		final int nbElems = content.size();
		if (nbElems == 0)
			/* That was easy */
			return Collections.emptyList();

		final List<List<U>> result = new ArrayList<List<U>>(n);
		final int nbPerColumn = nbElems / n;
		assert 0 < nbPerColumn;
		List<U> current = new ArrayList<U>(nbPerColumn);
		for (U u : content) {
			if (current.size() == nbPerColumn && result.size() < n) {
				/* Not the last column and column is full, build a new one */
				result.add(current);
				current = new ArrayList<U>(nbPerColumn);
			}
			current.add(u);
		}
		if (!current.isEmpty())
			result.add(current);
		assert result.size() <= n;
		return result;
	}

	protected final void displayText() {
		/* Required, because we read #actual* below */
		computeActualSize();

		/* Required, because we read #display below */
		computeDisplay();

		/* Sizes have been computed, now do the display */

		/* Required for the call to 'putFG' below */
		setPanels(buildPanel(actualWidthInCells, actualHeightInCells),
				buildPanel(actualWidthInCells, actualHeightInCells));

		columnsWidths = new int[display.size()];

		/* The current index in 'columnWidths' */
		int cidx = -1;

		int xoff = 0;
		for (List<U> column : display) {
			cidx++;
			int y = 0;
			int xlocal = 0;
			for (U u : column) {
				IColoredString<T> cs = u.toColoredString();
				int len = cs.length();
				if (maxWidth < xoff + len) {
					/* Too much text */
					if (xoff < maxWidth) {
						/* Let's trim 'cs' */
						final T color = cs.colorAt(maxWidth - xoff);
						cs.setLength(Math.max(maxWidth - (xoff + 1), 0));
						final IColoredString<T> buf = new IColoredString.Impl<T>();
						buf.append(cs);
						buf.append("…", color);
						cs = buf;
						len = cs.length();
					}
				}
				if (xlocal < len)
					xlocal = len;
				putFG(xoff, y++, cs);
			}
			columnsWidths[cidx] = xlocal;
			xoff += xlocal;
		}

	}

	protected void displayMargins(HColorCenter<? extends Color> cc, SizeManager szm) {
		final float bottomLeftX = getX();
		final float bottomLeftY = getY();
		final int pixelWidth = actualWidthInCells * szm.cellWidth;
		final int pixelHeight = actualHeightInCells * szm.cellHeight;
		// final int totalPixelWidth = pixelWidth + xmargin * 2;
		final int totalPixelHeight = pixelHeight + ymargin * 2;
		if (0 < xmargin) {
			/* The left rectangle */
			drawRectangle(cc, bottomLeftX - xmargin, bottomLeftY - ymargin, xmargin, totalPixelHeight);
			/* The right rectangle */
			drawRectangle(cc, bottomLeftX + pixelWidth, bottomLeftY - ymargin, xmargin, totalPixelHeight);
		}
		if (0 < ymargin) {
			/* The bottom rectangle */
			drawRectangle(cc, bottomLeftX, bottomLeftY - ymargin, pixelWidth, ymargin);
			/* The top rectangle */
			drawRectangle(cc, bottomLeftX, bottomLeftY + pixelHeight, pixelWidth, ymargin);
		}
	}

	/**
	 * @param x
	 *            The rectangle's bottom left x.
	 * @param y
	 *            The rectangle's bottom left y.
	 * @param w
	 *            The rectangle width.
	 * @param h
	 *            The rectangle height.
	 */
	protected void drawRectangle(HColorCenter<? extends Color> cc, float x, float y, float w, float h) {
		if (w == 0 || h == 0)
			return;
		if (x < 0 || y < 0)
			return;

		final ShapeRenderer sRender = new ShapeRenderer();
		sRender.begin(ShapeType.Filled);
		sRender.setColor(cc.get(marginColor));
		sRender.rect(x, y, w, h);
		sRender.end();
		sRender.dispose();
	}

	/* This method should NOT depend on #actualWidth and #actualHeight */
	private void computeDisplay() {
		if (display != null)
			return;

		List<List<U>> prev = display;
		for (int i = 1; i < 16; i++) {
			final Boolean b = fitsInNColumns(i);
			if (b == null) {
				/* Doesn't fit, and no need to try adding a column */
				if (prev != null) {
					/* Use previous number */
					display = prev;
				}
				/* else, well... use #display */

				assert display != null;
				break;
			} else {
				if (!b) {
					/*
					 * Doesn't fit, but worth to try increasing the number of
					 * columns
					 */
					continue;
				} else
					break;
				/* else it fits, we're good to go */
			}
		}

		assert display != null;
	}

	private void computeActualSize() {
		if (actualWidthInCells != -1) {
			/* Nothing to do */
			assert actualHeightInCells != -1;
			return;
		}

		if (display == null)
			computeDisplay();

		assert display != null;

		/* First compute actual width and height */
		actualWidthInCells = 0;
		actualHeightInCells = 0;

		for (List<U> column : display) {
			int xlocal = 0;
			for (U u : column) {
				final IColoredString<T> cs = u.toColoredString();
				int len = cs.length();
				if (maxWidth < actualWidthInCells + len) {
					/* We'll trim the display */
					len = maxWidth - actualWidthInCells;
				}
				if (xlocal < len)
					xlocal = len;
			}

			actualWidthInCells += xlocal;
			assert actualWidthInCells <= maxWidth;

			{
				final int ylocal = column.size();
				if (actualHeightInCells < ylocal) {
					if (maxHeight < ylocal)
						actualHeightInCells = maxHeight;
					else
						actualHeightInCells = ylocal;
				}
			}

			/* It should at most be == actually */
			if (maxWidth <= actualWidthInCells)
				/* No need to continue */
				break;
		}
	}
}
