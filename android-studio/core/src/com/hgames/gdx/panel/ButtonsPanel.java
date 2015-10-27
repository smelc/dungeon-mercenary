package com.hgames.gdx.panel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.hgames.shared.SquidLibCandidate;

import squidpony.annotation.Beta;
import squidpony.panel.IColoredString;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.gui.gdx.GroupCombinedPanel;
import squidpony.squidgrid.gui.gdx.SquidInput;
import squidpony.squidgrid.gui.gdx.SquidMouse;
import squidpony.squidgrid.gui.gdx.SquidPanel;

/**
 * A panel that layouts buttons vertically and centers them horizontally. It
 * offers various features:
 * 
 * <ul>
 * <li>It can display margins around buttons, with various {@link CornerStyle
 * styles}.</li>
 * <li>It returns a handler to detect mouse clicks on button.</li>
 * <li>If {@link #setShortcutCharacterColor(Color) configured}, the handler also
 * handles key shortcuts. In that case this panel highlights the shortcuts in
 * text automatically.</li>
 * <li>To handle what happens when buttons are clicked, you should implement the
 * unique abstract method {@link #selectedButton(int)}.</li>
 * </ul>
 * 
 * @author smelC
 * 
 * @param <T>
 *            The type of colors.
 */
@SquidLibCandidate
@Beta
public abstract class ButtonsPanel<T extends Color> extends GroupCombinedPanel<T> {

	protected final List<IColoredString<T>> buttonsTexts;

	/** The positions of buttons, set by {@link #putAll()} */
	protected/* @Nullable */List<Rectangle> buttons;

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

	protected CornerStyle cornerStyle = CornerStyle.ROUNDED;

	protected @Nullable T backgroundColor;

	protected @Nullable T shortcutCharacterColor;

	/**
	 * The shortcuts to select the buttons. Keys are the shortcuts (always in
	 * lowercase) while values are indexes of {@link #buttonsTexts}. Or
	 * {@code null} if shortcuts are disabled.
	 * 
	 * <p>
	 * Initialized and filled in {@link #putShortcut(int, IColoredString)}.
	 * </p>
	 */
	protected @Nullable Map<Character, Integer> shortcuts;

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
			throw new IllegalStateException(
					String.format("Cannot set a margin on an instance of %s that has no margin color",
							getClass().getSimpleName()));
		this.margin = val;
		return this;
	}

	/**
	 * @param style
	 * @return {@code this}
	 */
	public ButtonsPanel<T> setCornerStyle(CornerStyle style) {
		if (style == null)
			throw new NullPointerException("Style of corners should not be null");
		this.cornerStyle = style;
		return this;
	}

	/**
	 * @param color
	 *            The color to use to paint the background (ouside buttons). Or
	 *            {@code null} to disable background coloring.
	 * @return {@code this}
	 */
	public ButtonsPanel<T> setBackgroundColor(T color) {
		this.backgroundColor = color;
		return this;
	}

	/**
	 * @param color
	 *            The color to use to highlight shortcuts of buttons. Or
	 *            {@code null} to disable shortcuts.
	 * @return {@code this}
	 */
	public ButtonsPanel<T> setShortcutCharacterColor(T color) {
		this.shortcutCharacterColor = color;
		return this;
	}

	/**
	 * Displays this panel.
	 * 
	 * @return The {@link InputProcessor} to plug if you want
	 *         {@link #selectedButton(int)} to be called.
	 * @throws IllegalStateException
	 *             If {@code this} cannot be displayed, because it exceeds its
	 *             backer's size.
	 */
	public InputProcessor putAll() {
		{
			final int width = computeRequiredPixelWidth();
			final int availableW = pixelsWidth();
			if (availableW < width)
				throw new IllegalStateException(String.format(
						"Cannot layout %s. Required pixels width: %d. Pixels width available: %d",
						getClass().getSimpleName(), width, availableW));
			final int height = computeRequiredPixelHeight();
			final int availableH = pixelsHeight();
			if (availableH < height)
				throw new IllegalStateException(String.format(
						"Cannot layout %s. Required pixels height: %d. Pixels height available: %d",
						getClass().getSimpleName(), height, availableH));
		}

		final int verticallCells = computeRequiredCellsHeight();
		final int gridHeight = bg.gridHeight();

		final int totalVerticalMargin = gridHeight - verticallCells;
		int topMargin = totalVerticalMargin / 2;
		if (topMargin * 2 != totalVerticalMargin)
			topMargin++;

		final int nbButtons = buttonsTexts.size();

		this.buttons = new ArrayList<Rectangle>(nbButtons);

		if (backgroundColor != null) {
			/* Paint whole background */
			fillBG(backgroundColor);
		}

		int m = topMargin;
		/* In number of cells */
		final int buttonHeight = buttonCellsHeight();
		for (int i = 0; i < nbButtons; i++) {
			putButton(i, m);
			m += buttonHeight;
			m += interButtonMargin;
		}

		final InputMultiplexer result = new InputMultiplexer();
		/*
		 * First put the key handler. It'd be nice to use SquidLib's KeyHandler
		 * interface (it'd be more convenient in #selectedButton for complex
		 * inputs), but it requires more work.
		 */
		result.addProcessor(buildKeyInputProcessor());
		/*
		 * Then the mouse handler. SquidInput is required here, since it does
		 * the translation from libgdx's coordinates to SquidLib coordinates.
		 */
		result.addProcessor(new SquidInput(new SquidMouse(bg.cellWidth(), bg.cellHeight(), bg.gridWidth(),
				bg.gridHeight(), 0, 0, buildMouseInputProcessor())));
		return result;
	}

	/**
	 * Draws the margin. Because this uses a {@link ShapeRenderer}, margins do
	 * not move if {@code this} is moved (such as with
	 * {@link Actions#moveTo(float, float, float)}). This method's purpose is to
	 * draw margins in such a case.
	 * 
	 * <p>
	 * Remember that, when using {@link SquidPanel}s; margins (more generally:
	 * anything done with {@link ShapeRenderer}) should always be drawn after
	 * everything else, so when sliding/moving, your code should be like:
	 * 
	 * <pre>
	 * stage.act()   <- if the panel is moving
	 * stage.draw(); <- of course, 'stage' is the Stage containing {@code this}
	 * buttonsPanel.putMargins();
	 * </pre>
	 * </p>
	 */
	public void putMargins() {
		if (buttons == null)
			/* Not set yet */
			return;
		final int bound = buttons.size();
		/* index-based loop, to avoid allocating the Iterator */
		for (int i = 0; i < bound; i++) {
			final Rectangle r = buttons.get(i);
			displayMarginsAround(r.botLeftX, r.botLeftY, r.width, r.height);
		}
	}

	protected InputProcessor buildMouseInputProcessor() {
		return new InputAdapter() {

			@Override
			public boolean touchDown(int x, int y, int pointer, int button) {
				final int bound = buttons.size();
				for (int i = 0; i < bound; i++) {
					final Rectangle r = buttons.get(i);
					if (x < r.botLeftX)
						/* Too much to the left */
						continue;
					if (y < r.botLeftY - r.height)
						/* Too high */
						continue;
					if (r.botLeftY <= y)
						/* Too low */
						continue;
					if (r.botLeftX + r.width <= x)
						/* Too much to the right */
						continue;
					/* It's a hit! */
					selectedButton(i);
					return true;
				}

				return false;
			}

			@Override
			public boolean touchDragged(int screenX, int screenY, int pointer) {
				/* Not handled for now */
				return false;
			}

			@Override
			public boolean mouseMoved(int screenX, int screenY) {
				/* Not handled for now */
				return false;
			}

			@Override
			public boolean scrolled(int amount) {
				/* Not handled for now */
				return false;
			}
		};
	}

	protected InputProcessor buildKeyInputProcessor() {
		return new InputAdapter() {
			@Override
			public boolean keyTyped(char character) {
				if (shortcuts == null)
					return false;
				Integer buttonIndex = shortcuts.get(Character.toLowerCase(character));
				if (buttonIndex != null) {
					selectedButton(buttonIndex);
					return true;
				} else
					return false;
			}
		};
	}

	/**
	 * This method is called when the button at index {@code i} is hit.
	 * 
	 * @param i
	 *            The index of a button (starts at 0).
	 */
	protected abstract void selectedButton(int i);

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

		final ShapeRenderer renderer = new ShapeRenderer();
		renderer.begin(ShapeType.Filled);
		renderer.setColor(marginColor);

		/* Width of the button's inside */
		final int w = width * cw;
		/* Height of the button's inside */
		final int h = height * ch;

		if (cornerStyle == CornerStyle.ROUNDED || cornerStyle == CornerStyle.MISSING) {
			/* Left margin */
			renderer.rect(gdxx - margin, gdxy, margin, h);
			/* Right margin */
			renderer.rect(gdxx + w, gdxy, margin, h);
		} else {
			/* Left margin */
			renderer.rect(gdxx - margin, gdxy - margin, margin, h + (margin * 2));
			/* Right margin */
			renderer.rect(gdxx + w, gdxy - margin, margin, h + (margin * 2));
		}
		/* Bottom margin */
		renderer.rect(gdxx, gdxy - margin, w, margin);
		/* Top margin */
		renderer.rect(gdxx, gdxy + h, width * cw, margin);

		if (cornerStyle == CornerStyle.ROUNDED) {
			/* Bottom left */
			renderer.arc(gdxx, gdxy, margin, 180, 90);
			/* Top left */
			renderer.arc(gdxx, gdxy + h, margin, 90, 90);
			/* Top right */
			renderer.arc(gdxx + w, gdxy + h, margin, 0, 90);
			/* Bottom Right */
			renderer.arc(gdxx + w, gdxy, margin, 270, 90);
		}

		renderer.end();
		renderer.dispose();
	}

	protected int pixelsWidth() {
		return bg.cellWidth() * bg.gridWidth();
	}

	protected int pixelsHeight() {
		return bg.cellHeight() * bg.gridHeight();
	}

	/**
	 * Method that paint's the background of a button's inside.
	 * 
	 * @param xoff
	 *            The x offset
	 * @param yoff
	 *            The y offset
	 * @param width
	 *            The inside's width
	 * @param height
	 *            The inside's height
	 */
	protected void putButtonInside(int xoff, int yoff, int width, int height) {
		for (int x = 0; x < width; x++) {
			for (int w = 0; w < height; w++)
				putBG(x + xoff, w + yoff, insideButtonColor);
		}
	}

	/**
	 * @param buttonIndex
	 *            The index of the button for which the text is being built.
	 * @param text
	 * @return The text to display, with the coloring to highlight the shortcut.
	 */
	protected IColoredString<? extends T> putShortcut(int buttonIndex, IColoredString<T> text) {
		assert 0 <= buttonIndex && buttonIndex < buttonsTexts.size();
		if (shortcutCharacterColor == null)
			/* Shortcuts are disabled */
			return text;

		if (shortcuts == null)
			shortcuts = new HashMap<Character, Integer>();

		final IColoredString<T> result = new IColoredString.Impl<T>();
		boolean set = false;
		for (IColoredString.Bucket<T> bucket : text) {
			final String bucketText = bucket.getText();
			final T bucketColor = bucket.getColor();
			if (set) {
				/* Append the bucket to the result */
				result.append(bucketText, bucketColor);
			} else {
				final int bound = bucketText.length();
				/* Iterate over the bucket's text */
				for (int i = 0; i < bound; i++) {
					final char c = bucketText.charAt(i);
					if (set || shortcuts.containsKey(Character.toLowerCase(c))) {
						/*
						 * Shortcut already used or we went into the 'else'
						 * already.
						 */
						result.append(c, bucketColor);
					} else {
						/* Let's use 'c' as the shortcut! */
						result.append(c, shortcutCharacterColor);
						shortcuts.put(Character.toLowerCase(c), buttonIndex);
						set = true;
					}
				}
			}
		}
		return result;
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

		// final int cellsForMargin = cellsForMargin();

		/* Paint the button's inside's background */
		for (int x = 0; x < insideWidth; x++) {
			for (int w = 0; w < insideHeight; w++)
				putBG(x + left, w + y, insideButtonColor);
		}

		/* Now place text */
		putFG(center - textLength / 2, y + (insideHeight / 2), putShortcut(i, text));

		final int botLeftY = y + insideHeight;

		/* Finally, paint margins */
		displayMarginsAround(left, botLeftY, insideWidth, insideHeight);

		if (this.buttons == null)
			throw new NullPointerException(String.format("%s: this.buttons should not be null at this moment",
					getClass().getSimpleName()));

		this.buttons.add(new Rectangle(left, botLeftY, insideWidth, insideHeight));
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

	/**
	 * @author smelC
	 */
	protected static class Rectangle {

		/**
		 * The bottom left coordinate of this rectangle (in number of cells), in
		 * SquidLib's coordinates.
		 */
		protected final int botLeftX;
		/**
		 * The bottom left coordinate of this rectangle (in number of cells), in
		 * SquidLib's coordinates.
		 */
		protected final int botLeftY;

		/** The width of this rectangle, in number of cells */
		protected final int width;

		/** The height of this rectangle, in number of cells */
		protected final int height;

		public Rectangle(int botLeftX, int botLeftY, int width, int height) {
			this.botLeftX = check(botLeftX, "bottom left x");
			this.botLeftY = check(botLeftY, "bottom left y");
			this.width = check(width, "width");
			this.height = check(height, "height");
		}

		private int check(int i, String s) {
			if (i < 0)
				throw new IllegalStateException(String.format("Invalid rectangle component (%s): %d", s, i));
			return i;
		}

		@Override
		public String toString() {
			return String.format("Rectangle at (%d,%d): width %d, height %d", botLeftX, botLeftY, width,
					height);
		}
	}

	/**
	 * @author smelC
	 */
	public static enum CornerStyle {
		SQUARE, ROUNDED,
		/**
		 * A NES-like style (to my taste..). Try it, I can't explain it with
		 * sentences.
		 */
		MISSING,
	}
}
