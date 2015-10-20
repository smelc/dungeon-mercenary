package com.hgames.gdx.panel;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.annotation.Beta;
import squidpony.panel.IColoredString;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.gui.gdx.GroupCombinedPanel;
import squidpony.squidgrid.gui.gdx.SquidPanel;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.hgames.shared.SquidLibCandidate;

/**
 * A panel that layouts buttons vertically and centers them horizontally.
 * 
 * @author smelC
 * 
 * @param <T>
 *            The type of colors.
 */
@SquidLibCandidate
@Beta
public class ButtonsPanel<T extends Color> extends GroupCombinedPanel<T> {

	protected final List<IColoredString<T>> buttonsTexts;

	protected final T marginColor;
	protected final T insideButtonColor;

	/** The margin, in number of cells, in-between buttons */
	protected int interButtonMargin;

	/**
	 * The x-padding in-between a button's text and its margin, in number of
	 * cells. This padding is used at the left and the right.
	 */
	protected int xpadding;

	/**
	 * The y-padding in-between a button's text and its margin, in number of
	 * cells. This padding is used at the top and the bottom.
	 */
	protected int ypadding;

	/** The margin to show around each button, in number of pixels */
	protected int margin;

	/**
	 * @param bg
	 *            The backing background panel. Typically a {@link SquidPanel}.
	 * @param fg
	 *            The backing foreground panel. Typically a {@link SquidPanel}.
	 * @param buttonTexts
	 *            The text of buttons. It should not contain end of lines
	 *            (beware that this isn't checked).
	 * @param insideButtonColor
	 *            The color to use inside the buttons. Cannot be {@code null}!
	 * @param marginColor
	 *            The margin's color (can be {@code null} iff {@link #margin} is
	 *            left to 0).
	 * @throws IllegalStateException
	 *             In various cases of errors regarding sizes of panels.
	 */
	public ButtonsPanel(ISquidPanel<T> bg, ISquidPanel<T> fg, List<IColoredString<T>> buttonTexts,
			T insideButtonColor, @Nullable T marginColor) {
		super(bg, fg);
		this.buttonsTexts = new ArrayList<IColoredString<T>>(buttonTexts.size());
		this.buttonsTexts.addAll(buttonTexts);
		this.marginColor = marginColor;
		this.insideButtonColor = insideButtonColor;
	}

	/**
	 * @param val
	 *            The x-padding to use around a button's text (used at the left
	 *            and right), in number of cells.
	 * @return {@code this}
	 * @throws IllegalStateException
	 *             If {@code val} is negative.
	 */
	public ButtonsPanel<T> setXPadding(int val) {
		if (val < 0)
			throw new IllegalStateException("Padding should not be negative");
		this.xpadding = val;
		return this;
	}

	/**
	 * @param val
	 *            The y-padding to use around a button's text (used at the top
	 *            and bottom), in number of cells.
	 * @return {@code this}
	 * @throws IllegalStateException
	 *             If {@code val} is negative.
	 */
	public ButtonsPanel<T> setYPadding(int val) {
		if (val < 0)
			throw new IllegalStateException("Padding should not be negative");
		this.ypadding = val;
		return this;
	}

	/**
	 * @param val
	 *            The margin to use in-between buttons, in number of cells.
	 * @return {@code this}
	 * @throws IllegalStateException
	 *             If {@code val} is negative.
	 */
	public ButtonsPanel<T> setInterButtonMargin(int val) {
		if (val < 0)
			throw new IllegalStateException("Inter buttons margin should not be negative");
		this.interButtonMargin = val;
		return this;
	}

	/**
	 * @param val
	 *            The margin to use around buttons, in number of pixels.
	 * @return {@code this}
	 * @throws IllegalStateException
	 *             If {@code val} is negative.
	 */
	public ButtonsPanel<T> setMargin(int val) {
		if (val < 0)
			throw new IllegalStateException("Margin should not be negative");
		if (0 < val && marginColor == null)
			throw new IllegalStateException(String.format(
					"Cannot set a margin on an instance of %s that has no margin color", getClass()
							.getSimpleName()));
		this.margin = val;
		return this;
	}

	/**
	 * Displays this panel.
	 * 
	 * @throws IllegalStateException
	 *             If {@code this} cannot be displayed, because it exceeds its
	 *             backer's size.
	 */
	public void putAll() {
		{
			final int width = computeRequiredPixelWidth();
			final int availableW = pixelsWidth();
			if (availableW < width)
				throw new IllegalStateException(String.format(
						"Cannot layout %s. Required pixels width: %d. Pixels width available: %d", getClass()
								.getSimpleName(), width, availableW));
			final int height = computeRequiredPixelHeight();
			final int availableH = pixelsHeight();
			if (availableH < height)
				throw new IllegalStateException(String.format(
						"Cannot layout %s. Required pixels height: %d. Pixels height available: %d",
						getClass().getSimpleName(), height, availableH));
		}

		final int verticallCells = computeRequiredCellsHeight();
		final int gridHeight = bg.gridHeight();
		if (gridHeight < verticallCells)
			throw new IllegalStateException("Oopsy daisy, smelC you got it wrong");

		final int totalVerticalMargin = gridHeight - verticallCells;
		final int topMargin = totalVerticalMargin / 2;

		final int nbButtons = buttonsTexts.size();
		int m = topMargin;
		/* In number of cells */
		final int buttonHeight = buttonCellsHeight();
		for (int i = 0; i < nbButtons; i++) {
			putButton(i, m);
			m += buttonHeight;
			m += interButtonMargin;
		}
	}

	/**
	 * @param i
	 *            The button index with {@link #buttonsTexts}.
	 * @param y
	 *            The y offset from the panel's top.
	 */
	private void putButton(int i, int y) {
		final IColoredString<T> text = buttonsTexts.get(i);
		final int textLength = text.length();

		final int insideWidth = textLength + (xpadding * 2);
		final int insideHeight = 1 + (ypadding * 2);

		final int gridWidth = getGridWidth();
		final int center = gridWidth / 2;
		final int left = center - (insideWidth / 2);

		final int cellsForMargin = cellsForMargin();

		/* Paint the button's inside's background */
		for (int x = 0; x < insideWidth; x++) {
			for (int w = 0; w < insideHeight; w++)
				putBG(x + left, w + y + cellsForMargin, insideButtonColor);
		}

		/* Now place text */
		putFG(center - textLength / 2, y + cellsForMargin + ypadding, text);

		/* Finally, paint margins */
		displayMarginsAround(left, y + (cellsForMargin * 2), insideWidth, insideHeight);
	}

	/**
	 * @param botLeftX
	 *            The bottom left x cell of the button's inside, in squidlib's
	 *            coordinates ((0,0) is top left).
	 * @param botLeftY
	 *            The bottom left y cell of the button's inside, in squidlib's
	 *            coordinates ((0,0) is top left).
	 * @param width
	 *            The width of the button considered.
	 * @param height
	 *            The width of the button considered.
	 */
	protected void displayMarginsAround(int botLeftX, int botLeftY, int width, int height) {
		if (margin == 0)
			/* Nothing to do */
			return;

		/* Actor's bottom left */
		final float x = getX();
		final float y = getY();

		final int cw = bg.cellWidth();
		final int ch = bg.cellHeight();

		/* Button button left, in libgdx's coordinates */
		final float gdxx = x + botLeftX * cw;
		final float gdxy = y + ((bg.gridHeight() - botLeftY) * ch);
		/* Left margin */
		drawRectangle(gdxx - margin, gdxy - margin, margin, (height * ch) + (margin * 2), marginColor);
		/* Right margin */
		drawRectangle(gdxx + (width * cw), gdxy - margin, margin, (height * ch) + (margin * 2), marginColor);
		/* Bottom margin */
		drawRectangle(gdxx, gdxy - margin, width * cw, margin, marginColor);
		/* Top margin */
		drawRectangle(gdxx, gdxy + (height * ch), width * cw, margin, marginColor);
	}

	protected int pixelsWidth() {
		return bg.cellWidth() * bg.gridWidth();
	}

	protected int pixelsHeight() {
		return bg.cellHeight() * bg.gridHeight();
	}

	/**
	 * Draws a rectangle.
	 * 
	 * @param x
	 *            The rectangle's bottom left x.
	 * @param y
	 *            The rectangle's bottom left y.
	 * @param w
	 *            The rectangle width.
	 * @param h
	 *            The rectangle height.
	 * @param c
	 *            The rectangle's color.
	 */
	protected static void drawRectangle(float x, float y, float w, float h, Color c) {
		if (w == 0 || h == 0)
			return;
		if (x < 0 || y < 0)
			return;

		final ShapeRenderer sRender = new ShapeRenderer();
		sRender.begin(ShapeType.Filled);
		sRender.setColor(c);
		sRender.rect(x, y, w, h);
		sRender.end();
		sRender.dispose();
	}

	private int computeRequiredPixelWidth() {
		int maxButtonWidth = 0;
		for (IColoredString<?> cs : buttonsTexts) {
			final int local = cs.length();
			if (maxButtonWidth < local)
				maxButtonWidth = local;
		}
		final int nbCells = maxButtonWidth + (xpadding * 2);
		if (bg == null)
			throw new IllegalStateException("Backing panel must be set before computing required width");
		return (nbCells * bg.cellWidth()) + margin * 2;
	}

	private int computeRequiredPixelHeight() {
		final int nbButtons = buttonsTexts.size();
		if (nbButtons == 0)
			/* Avoid returning something negative (nbButtons - 1) below */
			return 0;
		final int nbCells = nbButtons + (nbButtons * 2 * ypadding) + ((nbButtons - 1) * interButtonMargin);
		if (bg == null)
			throw new IllegalStateException("Backing panel must be set before computing required width");
		return (nbCells * bg.cellHeight()) + (nbButtons * 2 * margin);
	}

	/**
	 * The difference with {@link #computeRequiredPixelHeight()} is that this
	 * method abstracts {@link #margin} in number of cells; and that it returns
	 * a number of cells, instead of a number of pixels.
	 */
	private int computeRequiredCellsHeight() {
		final int nbButtons = buttonsTexts.size();
		if (nbButtons == 0)
			/* Avoid returning something negative (nbButtons - 1) below */
			return 0;
		final int nbCells = nbButtons + (nbButtons * 2 * ypadding) + ((nbButtons - 1) * interButtonMargin);
		if (bg == null)
			throw new IllegalStateException("Backing panel must be set before computing required width");
		return nbCells + (cellsForMargin() * nbButtons * 2);
	}

	private int cellsForMargin() {
		if (margin == 0)
			return 0;
		else {
			final int cellHeight = bg.cellHeight();
			final int q = (margin / cellHeight);
			if (q * cellHeight == margin)
				/* margin size is proportional to cell size */
				return q;
			else
				return q + 1;
		}
	}

	/**
	 * This method does not consider {@link #interButtonMargin}.
	 */
	private int buttonCellsHeight() {
		/* The button's text */
		int result = 1;
		result += cellsForMargin() * 2;
		result += ypadding * 2;
		return result;
	}
}
