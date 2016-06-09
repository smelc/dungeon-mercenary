package com.hgames.gdx.panel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.BitmapFont.BitmapFontData;
import com.badlogic.gdx.graphics.g2d.BitmapFontCache;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.utils.Align;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.mutprimitive.MutableBoolean;
import com.hgames.shared.panel.SkeletalTextMenu;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.UIUtil;
import squidpony.squidgrid.gui.gdx.UIUtil.CornerStyle;

/**
 * A vertical text menu, with no padding in-between elements, and possibilities
 * of alignments (contrary to {@link TextMenu}).
 * 
 * <p>
 * This class is inspired from {@link HTextPanel} but they did not get merged to
 * avoid creating a monster. Quite a few things differ:
 * 
 * <ul>
 * <li>Handling of input</li>
 * <li>Wrapping: this class does not wrap text</li>
 * <li>Alignments: this class supports per line alignment.</li>
 * </ul>
 * </p>
 * 
 * @author smelC
 * @param <T>
 */
public abstract class TightTextMenu<T extends Color> extends SkeletalTextMenu<T> {

	public /* @Nullable */ T borderColor;

	public float borderSize;

	public CornerStyle borderStyle = CornerStyle.ROUNDED;

	/** Must contain values taken in {@link Align}. */
	public List<Integer> alignments;

	public Color defaultTextColor = Color.WHITE;

	protected final String truncate = "…";

	protected final BitmapFont font;

	protected final ScrollPane scrollPane;

	/**
	 * The actor whose size is adjusted to the text. When scrolling is required,
	 * it is bigger than {@link #scrollPane}.
	 */
	protected final Actor textActor;

	/** The inverse of {@link #shortcuts} BUT values aren't lowercase. */
	protected /* @Nullable */ Map<Integer, Character> stuctrohs;

	protected boolean yScrolling;

	/** Do not access directly, use {@link #getRenderer()} */
	private /* @Nullable */ ShapeRenderer renderer;

	/**
	 * The text to display MUST be set later on with
	 * {@link #layout(float, float, boolean, boolean)}.
	 * 
	 * @param markup
	 *            An optional way to compute markup.
	 * @param font
	 *            The font to use. It cannot be {@code null}. If {@code markup}
	 *            is non-{@code null}, markup will get enabled in {@code font}.
	 */
	public TightTextMenu(/* @Nullable */IMarkup<T> markup, final BitmapFont font) {
		super(markup);
		if (font == null)
			throw new NullPointerException(
					"Font should not be null when building a " + getClass().getSimpleName());
		this.font = font;
		if (markup != null)
			font.getData().markupEnabled |= true;
		this.textActor = new Actor() {
			@Override
			public void draw(Batch batch, float parentAlpha) {
				final float tx = textActor.getX();
				final float ty = textActor.getY();
				final float twidth = textActor.getWidth();
				final float theight = textActor.getHeight();

				final float height = scrollPane.getHeight();

				if (bgColor != null) {
					batch.end();

					final Matrix4 m = batch.getTransformMatrix();
					final ShapeRenderer sr = getRenderer();
					sr.setTransformMatrix(m);
					sr.begin(ShapeType.Filled);
					sr.setColor(bgColor);
					UIUtil.drawRectangle(renderer, tx, ty, twidth, theight, ShapeType.Filled, bgColor);
					sr.end();

					batch.begin();
				}

				if (TightTextMenu.this.font == null)
					throw new NullPointerException(
							"The font should be set when drawing a " + getClass().getSimpleName());
				if (TightTextMenu.this.buttons == null)
					throw new NullPointerException(
							"The text should be set when drawing a " + getClass().getSimpleName());

				float yscroll = scrollPane.getScrollY();

				float hauteur = height - font.getDescent();
				final float destx = tx;
				int i = 0;
				final BitmapFontCache cache = font.getCache();
				for (IColoredString<T> button : buttons) {
					cache.clear();
					final String toDisplay = applyMarkup(present(button, i));
					final int alignment = getAlignment(i);
					final GlyphLayout glyph = new GlyphLayout();
					final float desty = hauteur + yscroll;
					glyph.setText(font, toDisplay, 0, toDisplay.length(), defaultTextColor, twidth, alignment,
							/* do not wrap */ false, truncate);
					font.draw(batch, glyph, destx, desty);
					hauteur -= glyph.height;
					i++;
				}
			}
		};
		this.scrollPane = new ScrollPane(textActor);

		this.scrollPane.addListener(new InputListener() {
			@Override
			public boolean keyDown(InputEvent event, int keycode) {
				/* To receive key up */
				return true;
			}

			@Override
			public boolean keyUp(InputEvent event, int keycode) {
				if (keycode == Keys.UP || keycode == Keys.DPAD_UP || keycode == Keys.NUMPAD_8)
					return handleDirection(UIUtil.YMoveKind.UP);
				else if (keycode == Keys.DOWN || keycode == Keys.DPAD_DOWN || keycode == Keys.NUMPAD_2)
					return handleDirection(UIUtil.YMoveKind.DOWN);
				else if (keycode == Keys.PAGE_UP)
					return handleDirection(UIUtil.YMoveKind.PAGE_UP);
				else if (keycode == Keys.PAGE_DOWN)
					return handleDirection(UIUtil.YMoveKind.PAGE_DOWN);
				else if (keycode == Keys.ENTER && 0 <= focusIndex) {
					selectedButton(focusIndex);
					return true;
				} else
					return false;
			}

			@Override
			public boolean keyTyped(InputEvent event, char character) {
				boolean result = false;
				if (focusColor != null && 0 <= focusIndex) {
					if (vimShortcuts) {
						if (character == 'k')
							result |= handleDirection(UIUtil.YMoveKind.UP);
						else if (character == 'j')
							result |= handleDirection(UIUtil.YMoveKind.DOWN);
					}
				}

				if (shortcuts == null)
					return result;
				else {
					final Integer idx = shortcuts.get(Character.toLowerCase(character));
					if (idx == null)
						return result;
					else {
						selectedButton(idx);
						return result;
					}
				}
			}

			/**
			 * @param mk
			 * @return Whether something was done
			 */
			private boolean handleDirection(UIUtil.YMoveKind mk) {
				int newFocus = -2;
				boolean result = false;
				switch (mk) {
				case DOWN:
				case UP: {
					final boolean up = !mk.isDown();
					final MutableBoolean cycle = MutableBoolean.create(false);
					newFocus = findFocusIndex(up, cycle);
					if (yScrolling) {
						final int mult = up ? -1 : 1;
						final float scrollY = scrollPane.getScrollY();
						if (cycle.b)
							/* Like PAGE_DOWN/PAGE_UP */
							scrollPane.setScrollPercentY(-mult);
						else
							/*
							 * We wanna move exactly of the height of one item
							 */
							scrollPane.setScrollY(scrollY + (font.getData().lineHeight * mult));
						result |= true;
					}
					break;
				}
				case PAGE_DOWN:
				case PAGE_UP: {
					final boolean up = !mk.isDown();
					if (yScrolling) {
						scrollPane.setScrollPercentY(up ? 0 : 1);
						result |= true;
					}
					newFocus = findFullMoveFocusIndex(up);
					break;
				}
				}

				if (focusColor == null || buttonsMarginColor != null || focusIndex < 0) {
					if (result)
						displayChanged();
					return result;
				}

				if (newFocus < 0) {
					/* Invalid */
					if (result)
						displayChanged();
					return result;
				}

				/* Valid */
				final int oldFocus = focusIndex;
				final int nbChildren = buttons.size();
				if (0 == nbChildren) {
					Global.errLog(Tags.MENUS, "Cannot switch focused button from " + oldFocus + " to "
							+ focusIndex + ", because there are no children actors. This is a bug.");
				} else {
					if (oldFocus < nbChildren && focusIndex < nbChildren) {
						/* Can do it */
						focusIndex = newFocus;
						displayChanged();
						result |= true;
					} else {
						Global.errLog(Tags.MENUS,
								"Cannot switch focused button from " + oldFocus + " to " + focusIndex
										+ ", because valid indexes are [0," + (nbChildren - 1)
										+ "]. This is a bug.");
						return result;
					}
				}
				if (result)
					displayChanged();
				return result;
			}
		});

		this.textActor.addListener(new InputListener() {

			@Override
			public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
				/* We want to receive touchUp */
				return true;
			}

			@Override
			public void touchUp(InputEvent event, float x, float y_, int pointer, int button) {
				System.out.println("y_: " + y_);
				final float y = y_ - scrollPane.getScrollY();
				System.out.println("y: " + y);
				final float fbuttonIndex = y / font.getData().lineHeight;
				final int buttonIndex = MathUtils.round(fbuttonIndex);
				System.out.println("buttonIndex: " + buttonIndex);
				if (buttonIndex < 0) {
					Global.errLog(Tags.MENUS,
							"Unexpected button index in " + TightTextMenu.class.getSimpleName() + ": "
									+ buttonIndex + ". Skipping this event.");
					return;
				}
				final int nbb = buttons.size();
				if (buttons.size() <= buttonIndex)
					/*
					 * Can happen if 'stretchVertically' was specified as
					 * layout.
					 */
					return;
				/*
				 * Because I index buttons from top to bottom, but in libgdx, a
				 * bigger y means more at the top.
				 */
				final int realIndex = (nbb - 1) - buttonIndex;
				System.out.println("realIndex: " + realIndex);
				/* Data is valid */
				if (doNotBind != null && doNotBind.contains(realIndex))
					return;
				/* Callback is authorized. Let's do it. */
				selectedButton(realIndex);
				return;
			}

		});
	}

	public void addButtons(List<IColoredString<T>> text) {
		this.buttons.addAll(text);

		int idx = 0;
		for (IColoredString<T> button : text) {
			contributeShortcut(button, idx);
			idx++;
		}
	}

	/**
	 * This method sets the sizes of {@link #scrollPane} and {@link #textActor}.
	 * This method MUST be called before rendering.
	 * 
	 * @param maxWidth
	 *            The maximum width that the scrollpane can take (equal or
	 *            smaller than the width of the text actor).
	 * @param maxHeight
	 *            The maximum height that the scrollpane can take (equal or
	 *            smaller than the height of the text actor).
	 * @param stretchHorizontally
	 *            Whether the {@link ScrollPane} must be extended to
	 *            {@code maxWidth} if the text's width is less than
	 *            {@code maxWidth}.
	 * @param stretchVertically
	 *            Whether the {@link ScrollPane} must be extended to
	 *            {@code maxHeight} if the text's height is less than
	 *            {@code maxHeight}.
	 */
	public void layout(float maxWidth, float maxHeight, boolean stretchHorizontally,
			boolean stretchVertically) {
		if (font == null)
			throw new NullPointerException(
					"The font should be set before calling " + getClass().getSimpleName() + "::init");

		{
			/* Width business */
			final GlyphLayout layout = new GlyphLayout();

			float textWidth = 0;
			int buttonIdx = 0;

			for (IColoredString<T> button : buttons) {
				final String toDisplay = applyMarkup(present(button, buttonIdx));
				layout.setText(font, toDisplay, 0, toDisplay.length(), defaultTextColor, maxWidth,
						getAlignment(buttonIdx), false, truncate);
				textWidth = Math.max(textWidth, layout.width);
				layout.reset();
				buttonIdx++;
			}

			final float scrollPaneWidth;

			if (textWidth < maxWidth)
				/*
				 * Make the ScrollPane stretch if text doesn't consume entire
				 * width
				 */
				scrollPaneWidth = stretchHorizontally ? maxWidth : textWidth;
			else
				scrollPaneWidth = maxWidth;

			textActor.setWidth(textWidth);
			scrollPane.setWidth(scrollPaneWidth);
		}

		{
			/* Height business */
			final BitmapFontData data = font.getData();
			final int nbb = buttons.size();
			final float totalTextHeight = data.lineHeight * nbb;
			assert 0 <= totalTextHeight;
			final float textHeight;
			if (totalTextHeight < maxHeight)
				/*
				 * If the text panel is higher than the text, make the text fit
				 * the panel if 'stretchVertically' is set.
				 */
				textHeight = stretchVertically ? maxHeight : totalTextHeight;
			else
				textHeight = totalTextHeight;
			textActor.setHeight(textHeight);
			yScrolling = maxHeight < textHeight;
			scrollPane.setHeight(/* Maybe not the entire height */ Math.min(textHeight, maxHeight));

			yScrollingCallback();
		}
	}

	/**
	 * Draws the border. You have to call this method manually, because the
	 * border is outside the actor and hence should be drawn at the very end,
	 * otherwise it can get overwritten by UI element.
	 * 
	 * @param batch
	 */
	public void drawBorder(Batch batch) {
		if (borderColor != null && 0 < borderSize) {
			final boolean reset = batch.isDrawing();
			if (reset)
				batch.end();

			final ShapeRenderer sr = getRenderer();
			final Matrix4 m = batch.getTransformMatrix();
			sr.setTransformMatrix(m);
			sr.begin(ShapeType.Filled);
			sr.setColor(borderColor);
			UIUtil.drawMarginsAround(sr, scrollPane.getX(), scrollPane.getY(), scrollPane.getWidth(),
					scrollPane.getHeight() - 1, borderSize, borderColor, borderStyle, 1f, 1f);
			sr.end();

			if (reset)
				batch.begin();
		}
	}

	/**
	 * @return The {@link ScrollPane} containing {@link #getTextActor()}.
	 */
	public ScrollPane getScrollPane() {
		return scrollPane;
	}

	/**
	 * @return The {@link Actor} where the text is drawn. It may be bigger than
	 *         {@link #getScrollPane()}.
	 */
	public Actor getTextActor() {
		return textActor;
	}

	/**
	 * @return The font used, if set.
	 */
	public /* @Nullable */ BitmapFont getFont() {
		return font;
	}

	public void dispose() {
		if (renderer != null)
			renderer.dispose();
	}

	/**
	 * Callback done when a button is selected.
	 * 
	 * @param index
	 */
	protected abstract void selectedButton(int index);

	/**
	 * Callback done when there is something to redraw.
	 */
	protected abstract void displayChanged();

	protected boolean canBeShortcut(char c) {
		return Character.isLetter(c);
	}

	protected int getAlignment(int buttonIdx) {
		if (alignments == null)
			return Align.center;
		final Integer r = alignments.get(buttonIdx);
		return r == null ? Align.center : r;
	}

	/**
	 * Callback done after setting {@link #yScrolling}.
	 */
	protected void yScrollingCallback() {
		if (yScrolling) {
			scrollPane.setFadeScrollBars(false);
			scrollPane.setForceScroll(false, true);
		}
	}

	/**
	 * @param ics
	 *            Text set when building {@code this}
	 * @param buttonIndex
	 *            The index of {@code ics}' corresponding button in
	 *            {@link #buttons}.
	 * @return The text to display to screen. If you wanna
	 *         {@link squidpony.IColorCenter#filter(IColoredString) filter} your
	 *         text, do it here.
	 */
	protected IColoredString<T> present(IColoredString<T> ics, int buttonIndex) {
		final IColoredString<T> in;
		if (buttonIndex == focusIndex && focusColor != null) {
			/* Set focus color */
			in = IColoredString.Impl.create(ics.toString(), focusColor);
		} else
			in = ics;

		IColoredString<T> result = in;

		if (shortcuts != null && shortcuts.values().contains(buttonIndex) && shortcutCharacterColor != null) {
			/* This button has a shortcut, let's show it with a color */
			final Character character = stuctrohs.get(buttonIndex);
			final int index = ics.toString().indexOf(character);
			assert 0 <= index;
			if (0 <= index) {
				/* Make a defensive copy */
				result = IColoredString.Impl.clone(result);
				result = Utils.setColorAt(result, index, shortcutCharacterColor);
			}
			/* else should not happen */
		}

		return result;
	}

	/**
	 * @param ics
	 * @return The text obtained after applying {@link #markup}.
	 */
	protected String applyMarkup(IColoredString<T> ics) {
		return markup == null ? ics.toString() : ics.presentWithMarkup(markup);
	}

	/**
	 * @param prev
	 *            Whether the previous index must be searched, or the next one.
	 * @param cycle
	 *            Where to record if the returned index was found by cycling
	 *            over the list of buttons.
	 * @return The index to use, or {@code -1} if not found.
	 */
	protected int findFocusIndex(boolean prev, MutableBoolean cycle) {
		int current = focusIndex;
		if (current < 0)
			/* No current index */
			return -1;
		final int nbb = buttons.size();
		if (nbb <= current)
			/* No current index */
			return -1;
		current = incrementIndex(current, prev, cycle);
		while (current != focusIndex && 0 <= current && current < nbb) {
			if ((unbindable == null || !unbindable.contains(current))
					&& (doNotBind == null || !doNotBind.contains(current)))
				return current;
			current = incrementIndex(current, prev, cycle);
		}
		return -1;
	}

	/**
	 * @param up
	 *            Whether the first index must be searched, or the last one.
	 * @return The index to use, or {@code -1} if not found.
	 */
	protected int findFullMoveFocusIndex(boolean up) {
		final int nbb = buttons.size();
		if (nbb == 0)
			return -1;
		int current = up ? 0 : nbb - 1;
		final int inc = up ? 1 : -1;
		while (0 <= current && current < nbb) {
			if (unbindable == null || !unbindable.contains(current))
				return current;
			current += inc;
		}
		return -1;
	}

	/**
	 * @param text
	 * @param buttonIndex
	 *            The index of the button for which the text is being built.
	 */
	protected void contributeShortcut(IColoredString<T> text, int buttonIndex) {
		assert 0 <= buttonIndex && buttonIndex < buttons.size();
		if (shortcutCharacterColor == null || (doNotBind != null && doNotBind.contains(buttonIndex)))
			/*
			 * Shortcuts are disabled or no shortcut should be put on this
			 * button
			 */
			return;

		if (shortcuts == null) {
			shortcuts = new HashMap<>();
			assert stuctrohs == null;
			stuctrohs = new HashMap<>();
		}

		final Set<Character> boundAlready = shortcuts.keySet();

		for (IColoredString.Bucket<T> bucket : text) {
			final String s = bucket.getText();
			final int len = s.length();
			for (int i = 0; i < len; i++) {
				final char root = s.charAt(i);
				final char char_ = Character.toLowerCase(root);
				if (boundAlready.contains(char_))
					continue;
				if (!canBeShortcut(char_))
					continue;
				if (vimShortcuts && (char_ == 'j' || char_ == 'k'))
					continue;
				if (unbindable != null && (unbindable.contains(char_) || unbindable.contains(root)))
					continue;
				/* Can do */
				shortcuts.put(char_, buttonIndex);
				stuctrohs.put(buttonIndex, root);
				return;
			}
		}

		/* Could not be bound */
	}

	/**
	 * @return A fresh renderer.
	 */
	protected ShapeRenderer buildRenderer() {
		return new ShapeRenderer();
	}

	/**
	 * @return The renderer to use.
	 */
	protected ShapeRenderer getRenderer() {
		if (renderer == null)
			renderer = buildRenderer();
		return renderer;
	}

	/**
	 * @param cycle
	 *            Where to record if the returned index was found by cycling
	 *            over the list of buttons.
	 */
	/*
	 * This method handles that arrow keys (hence the button with focus) can
	 * loop through buttons.
	 */
	private int incrementIndex(int i, boolean prev, MutableBoolean cycle) {
		if (prev) {
			if (i == 0) {
				cycle.b |= true;
				return buttons.size() - 1;
			} else
				return i - 1;
		} else {
			if (i == buttons.size() - 1) {
				cycle.b |= true;
				return 0;
			} else
				return i + 1;
		}
	}

}
