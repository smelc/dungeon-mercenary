package com.hgames.gdx.panel;

import java.util.HashMap;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.utils.SnapshotArray;
import com.hgames.shared.Global;
import com.hgames.shared.SquidLibCandidate;
import com.hgames.shared.Tags;
import com.hgames.shared.panel.SkeletalTextMenu;

import squidpony.SquidTags;
import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.UIUtil;
import squidpony.squidgrid.gui.gdx.UIUtil.CornerStyle;

/**
 * @author smelC
 */
@SquidLibCandidate
public abstract class TextMenu<T extends Color> extends SkeletalTextMenu<T> {

	/** Should be set before calling {@link #prepare()}. */
	public /* @Nullable */ BitmapFont font;

	protected final ScrollPane scrollPane;
	protected final VerticalGroup group;

	/**
	 * The style to use for the buttons' corners. Do not set to {@code null}.
	 */
	public CornerStyle cornerStyle = CornerStyle.ROUNDED;

	private /* @Nullable */ ShapeRenderer renderer;

	public TextMenu(/* @Nullable */ BitmapFont font, /* @Nullable */ IMarkup<T> markup) {
		super(markup);

		this.font = font;

		this.group = new VerticalGroup();
		this.scrollPane = new ScrollPane(group);

		this.yMarginOffset = font == null ? 0 : font.getDescent();
	}

	@Override
	public int addButton(IColoredString<T> ics) {
		String xpadding = "";
		if (0 <= xspacePadding) {
			for (int i = 0; i < xspacePadding; i++)
				xpadding += " ";
		}
		/* else #xspacePadding contains garbage */
		final IColoredString<T> buf = IColoredString.Impl.create();
		buf.append(xpadding, null);
		buf.append(ics);
		buf.append(xpadding, null);
		this.buttons.add(buf);
		return this.buttons.size() - 1;
	}

	public void addButtons(Iterable<? extends IColoredString<T>> icss) {
		for (IColoredString<T> ics : icss)
			addButton(ics);
	}

	/**
	 * Sets the font in a "smart" manner, because it sets {@link #yMarginOffset}
	 * accordingly.
	 * 
	 * @param font
	 */
	public void setFont(BitmapFont font) {
		this.font = font;
		this.yMarginOffset = font.getDescent();
	}

	@Override
	public void prepare() {
		if (font == null)
			throw new IllegalStateException(
					"The font must be set before calling " + getClass().getSimpleName() + "::prepare()");

		if (markup != null)
			font.getData().markupEnabled |= true;

		int buttonIndex = -1;
		for (IColoredString<T> button : buttons) {
			buttonIndex++;
			final int fbuttonIndex = buttonIndex;
			/* This handles creation of bindings */
			final String text = computeText(buttonIndex, button);
			final Actor a = new TextButton(text, buildTextButtonStyle()) {
				@Override
				public void draw(Batch batch, float parentAlpha) {
					batch.end();
					if (insideButtonBGColor != null) {
						if (renderer == null)
							renderer = buildRenderer();
						renderer.begin(ShapeType.Filled);
						renderer.setColor(insideButtonBGColor);
						renderer.rect(getX(), getY() + 1 + yMarginOffset, getWidth(), getHeight());
						renderer.end();
					}
					{
						final T marginColor;
						if (0 < buttonMargin) {
							if (fbuttonIndex == focusIndex && focusColor != null)
								marginColor = focusColor;
							else
								marginColor = buttonsMarginColor;
							drawMarginsAround(this, marginColor);
						}
					}
					batch.begin();
					super.draw(batch, parentAlpha);
				}
			};
			a.addListener(new InputListener() {
				@Override
				public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
					/* To receive touchUp */
					return button == Input.Buttons.LEFT || button == Input.Buttons.FORWARD;
				}

				@Override
				public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
					assert button == Input.Buttons.LEFT || button == Input.Buttons.FORWARD;
					selectedButton(fbuttonIndex);
				}

			});
			this.group.addActor(a);
		}

		this.group.addListener(new InputListener() {

			@Override
			public boolean keyUp(InputEvent event, int keycode) {
				if (keycode == Keys.UP || keycode == Keys.DPAD_UP || keycode == Keys.NUMPAD_8)
					return handleDirection(MoveKind.UP);
				else if (keycode == Keys.DOWN || keycode == Keys.DPAD_DOWN || keycode == Keys.NUMPAD_2)
					return handleDirection(MoveKind.DOWN);
				else if (keycode == Keys.PAGE_UP)
					return handleDirection(MoveKind.PAGE_UP);
				else if (keycode == Keys.PAGE_DOWN)
					return handleDirection(MoveKind.PAGE_DOWN);
				else if (keycode == Keys.ENTER && 0 <= focusIndex) {
					selectedButton(focusIndex);
					return true;
				} else
					return false;
			}

			@Override
			public boolean keyTyped(InputEvent event, char character) {
				if (focusColor != null && buttonsMarginColor != null && 0 <= focusIndex) {
					if (character == 'k')
						handleDirection(MoveKind.UP);
					else if (character == 'j')
						handleDirection(MoveKind.DOWN);
				}

				if (shortcuts == null)
					return false;
				else {
					final Integer idx = shortcuts.get(Character.toLowerCase(character));
					if (idx == null)
						return false;
					else {
						selectedButton(idx);
						return true;
					}
				}
			}

			/**
			 * @param mk
			 * @return Whether something was done
			 */
			private boolean handleDirection(MoveKind mk) {
				if (focusColor != null && buttonsMarginColor != null && 0 <= focusIndex) {
					int newFocus = -2;
					switch (mk) {
					case DOWN:
						newFocus = findFocusIndex(false);
						break;
					case UP:
						newFocus = findFocusIndex(true);
						break;
					case PAGE_DOWN:
						newFocus = findFullMoveFocusIndex(false);
						break;
					case PAGE_UP:
						newFocus = findFullMoveFocusIndex(true);
						break;
					}
					if (0 <= newFocus) {
						/* Valid */
						final int oldFocus = focusIndex;
						final SnapshotArray<Actor> children = group.getChildren();
						if (children.size == 0) {
							Global.log(Tags.MENUS, "Cannot switch focused button from " + oldFocus + " to "
									+ focusIndex + ", because there are no children actors. This is a bug.");
							return false;
						} else {
							if (oldFocus < children.size && focusIndex < children.size) {
								/* Can do it */
								focusIndex = newFocus;
								/* Unfocus */
								drawMarginsAround(children.items[oldFocus], buttonsMarginColor);
								drawMarginsAround(children.items[newFocus], focusColor);
								return true;
							} else {
								Global.log(Tags.MENUS,
										"Cannot switch focused button from " + oldFocus + " to " + focusIndex
												+ ", because valid indexes are [0," + (children.size - 1)
												+ "]. This is a bug.");
								return false;
							}
						}
					} else
						return false;
				} else
					return false;
			}
		});

		doLayout();
	}

	/**
	 * This method must be called after {@link #prepare()}.
	 * 
	 * @param buttonIndex
	 *            An index returned by {@link #addButton(IColoredString)}.
	 * @param listener
	 *            The listener to add
	 */
	public void addListener(int buttonIndex, EventListener listener) {
		final SnapshotArray<Actor> children = this.group.getChildren();
		if (children.size <= buttonIndex) {
			Global.log(SquidTags.LAYOUT,
					getClass().getSimpleName() + ": no such button index: " + buttonIndex);
			return;
		}
		final Actor actor = children.items[buttonIndex];
		actor.addListener(listener);
	}

	/**
	 * Convenience method equivalent to {@code addListener(0, listeners[0]);
	 * addListener(1, listeners[1]); ...}
	 * 
	 * @param listeners
	 */
	public void addListeners(EventListener[] listeners) {
		int i = 0;
		for (EventListener listener : listeners)
			addListener(i++, listener);
	}

	public VerticalGroup getGroup() {
		return group;
	}

	public ScrollPane getMasterGroup() {
		return scrollPane;
	}

	public void dispose() {
		if (renderer != null)
			renderer.dispose();
	}

	/**
	 * @param idx
	 *            Callback done when the {@code idx}-th button's shortcut is
	 *            pressed.
	 */
	protected abstract void selectedButton(int idx);

	/**
	 * @param buttonIndex
	 * @param ics
	 * @return The text, and the shortcut, if any.
	 */
	protected String computeText(int buttonIndex, IColoredString<T> ics) {
		final String result;
		if (markup == null)
			/* Cannot do shortcuts */
			result = ics.toString();
		else {
			final IColoredString<T> todo;
			if (shortcutCharacterColor != null) {
				/* Can do shortcuts */
				todo = IColoredString.Impl.create();
				boolean done = false;
				for (IColoredString.Bucket<T> bucket : ics) {
					final String bucketText = bucket.getText();
					final T bucketColor = bucket.getColor();
					if (done)
						/* Shortcut done in earlier bucket */
						todo.append(bucketText, bucketColor);
					else {
						final int bound = bucketText.length();
						for (int i = 0; i < bound; i++) {
							final char c = bucketText.charAt(i);
							final char lc = Character.toLowerCase(c);
							if ((shortcuts != null && shortcuts.containsKey(lc)) || !canBeShortcut(lc) || done
									|| (unbindable != null && unbindable.contains(lc)))
								/*
								 * Shortcut done earlier in this bucket or
								 * should not be bound
								 */
								todo.append(c, bucketColor);
							else {
								/* should bind */
								if (shortcuts == null)
									shortcuts = new HashMap<>();
								shortcuts.put(lc, buttonIndex);
								todo.append(c, shortcutCharacterColor);
								done = true;
							}
						}
					}
				}
			} else
				todo = ics;
			result = todo.presentWithMarkup(markup);
		}

		return result;
	}

	protected TextButtonStyle buildTextButtonStyle() {
		return new TextButtonStyle(null, null, null, font);
	}

	protected void doLayout() {
		final float width = group.getWidth();

		if (width <= 0)
			/* Not set */
			return;

		final float height = group.getHeight();

		scrollPane.setSize(width, height);

		final int nbb = buttons.size();
		float requiredHeight = nbb * getFontHeight();
		requiredHeight += buttonMargin * 2 * nbb;

		final float pad;
		if (requiredHeight <= height)
			/* Can display everything */
			pad = (height - requiredHeight) / (nbb + 1);
		else
			pad = (buttonMargin * 2) + paddingWhenScrolling;

		group.padTop(pad);
		group.space(pad);
		group.padBottom(pad);
	}

	protected void drawMarginsAround(Actor a, T color) {
		if (color == null)
			return;
		if (renderer == null)
			renderer = buildRenderer();
		UIUtil.drawMarginsAround(renderer, a.getX(), a.getY() + yMarginOffset, a.getWidth(), a.getHeight(),
				buttonMargin, color, cornerStyle, 1f, 1f);
	}

	protected boolean canBeShortcut(char c) {
		final char lc = Character.toLowerCase(c);
		if (unbindable != null && unbindable.contains(lc))
			return false;
		return Character.isLetter(lc);
	}

	/**
	 * @param prev
	 *            Whether the previous index must be searched, or the next one.
	 * @return The index to use, or {@code -1} if not found.
	 */
	protected int findFocusIndex(boolean prev) {
		int current = focusIndex;
		final int nbb = buttons.size();
		if (current < 0 || nbb <= current)
			/* No current index */
			return -1;
		current = incrementIndex(current, prev);
		while (current != focusIndex && 0 <= current && current < nbb) {
			if (unbindable == null || !unbindable.contains(current))
				return current;
			current = incrementIndex(current, prev);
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

	protected float getFontHeight() {
		return font.getLineHeight();
	}

	protected ShapeRenderer buildRenderer() {
		return new ShapeRenderer();
	}

	/*
	 * This method handles that arrow keys (hence the button with focus) can
	 * loop through buttons.
	 */
	private int incrementIndex(int i, boolean prev) {
		if (prev)
			return i == 0 ? buttons.size() - 1 : i - 1;
		else
			return i == buttons.size() - 1 ? 0 : i + 1;
	}

	/**
	 * @author smelC
	 */
	protected static enum MoveKind {
		UP, DOWN, PAGE_DOWN, PAGE_UP
	}
}
