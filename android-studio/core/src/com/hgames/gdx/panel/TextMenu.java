package com.hgames.gdx.panel;

import java.util.HashMap;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.BitmapFont.BitmapFontData;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.utils.SnapshotArray;
import com.hgames.gdx.actor.HInMenuButton;
import com.hgames.shared.Global;
import com.hgames.shared.SquidLibCandidate;
import com.hgames.shared.Tags;
import com.hgames.shared.panel.SkeletalButtonsMenu;

import squidpony.SquidTags;
import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.UIUtil;
import squidpony.squidgrid.gui.gdx.UIUtil.CornerStyle;

/**
 * A menu for text buttons such as the one on the right of this
 * <a href="https://twitter.com/hgamesdev/status/715220643155935234">tweet</a>.
 * 
 * <p>
 * This menu supports scrolling, keyboard shortcuts (both for individual buttons
 * and for arrows/pads).
 * </p>
 * 
 * <p>
 * The usual way to use this menu is as follows:
 * 
 * <pre>
 * final TextMenu<Color> menu = new TextMenu(font, new GDXMarkup()) {
 * 
 * 	&#64;Override
 * 	protected void selectedButton(int i) {
 * 		if (i == 0)
 * 			start();
 * 		else if (i == 1)
 * 			save();
 * 		else if (i == 2)
 * 			quite();
 * 		else
 * 			shouldNotHappen();
 * 	}
 * 
 * };
 * menu.addButton(IColoredString.Impl.create("start", null));
 * menu.addButton(IColoredString.Impl.create("save", null));
 * menu.addButton(IColoredString.Impl.create("quit", null));
 * 
 * final ScrollPane master = menu.getMasterGroup();
 * stage.addActor(master);
 * master.setSize(..., ...); <- use screen size if you want full screen. See ScrollPane's documentation
 *                              about why we set the master's size, and not the size of menu.getGroup()
 * master.layout();
 * 
 * menu.prepare();
 * 
 * stage.setKeyboardFocus(master);
 * Gdx.input.setInputProcessor(stage);
 * stage.draw();
 * </pre>
 * </p>
 * 
 * <p>
 * You should use {@link #getGroup()} and {@link #getMasterGroup()} to tune
 * internal things to your liking.
 * </p>
 * 
 * @author smelC
 */
@SquidLibCandidate
public abstract class TextMenu<T extends Color> extends SkeletalButtonsMenu<T> {

	/**
	 * Should be set before calling {@link #prepare()}. You should likely set
	 * this font using {@link #setFont(BitmapFont)}.
	 */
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

		this.group = new VerticalGroup() {
			@Override
			public void draw(Batch batch, float parentAlpha) {
				if (bgColor != null) {
					batch.end();
					/* Draw the background */
					final Matrix4 m = batch.getTransformMatrix();
					final ShapeRenderer sr = getRenderer();
					sr.setTransformMatrix(m);
					UIUtil.drawRectangle(sr, group.getX(), group.getY(), group.getWidth(), group.getHeight(),
							ShapeType.Filled, bgColor);
					batch.begin();
				}

				super.draw(batch, parentAlpha);
			}
		};
		this.scrollPane = new ScrollPane(group);

		/*
		 * This alone (no 'pad*' in 'prepare()) gives the good looking result,
		 * but the mouse click area doesn't exactly cover the button (set debug
		 * on TextButton to see that)
		 */
		// this.yMarginOffset = font == null ? 0 : font.getDescent();
	}

	public void setFont(BitmapFont font) {
		this.font = font;
	}

	/**
	 * This method MUST be called before drawing.
	 */
	public void prepare() {
		if (font == null)
			throw new IllegalStateException(
					"The font must be set before calling " + getClass().getSimpleName() + "::prepare()");

		final BitmapFontData fdata = font.getData();

		if (markup != null)
			fdata.markupEnabled |= true;

		int buttonIndex = -1;

		for (IColoredString<T> button : buttons) {
			buttonIndex++;
			final int fbuttonIndex = buttonIndex;
			/* This handles creation of bindings */
			final String text = computeText(buttonIndex, button);
			final TextButton a = new HInMenuButton<T>(button, text,
					new TextButtonStyle(null, null, null, font), fbuttonIndex) {

				@Override
				public void recomputeText() {
					/* Nothing to do */
				}

				@Override
				protected T getInsideButtonBGColor() {
					return TextMenu.this.insideButtonBGColor;
				}

				@Override
				protected ShapeRenderer getRenderer() {
					return TextMenu.this.getRenderer();
				}

				@Override
				protected float getButtonMargin() {
					return TextMenu.this.buttonBorder;
				}

				@Override
				protected int getFocusIndex() {
					return TextMenu.this.focusIndex;
				}

				@Override
				protected T getFocusColor() {
					return TextMenu.this.focusColor;
				}

				@Override
				protected T getButtonsMarginColor() {
					return TextMenu.this.buttonsBorderColor;
				}

				@Override
				protected void drawMarginsAroundButton(T marginColor, Matrix4 transformMatrix) {
					TextMenu.this.drawMarginsAroundButton(this, marginColor, transformMatrix);
				}
			};
			/*
			 * For the mouse listener to cover the whole background (and a bit
			 * of the top margin :-(). I can't get a better result.
			 */
			a.padBottom(-fdata.descent);
			a.padTop(fdata.descent);
			/* To see what I mean in the previous comment: */
			// a.setDebug(true);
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

		this.scrollPane.addListener(new InputListener() {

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
				if (focusColor != null && buttonsBorderColor != null && 0 <= focusIndex) {
					if (vimShortcuts) {
						if (character == 'k')
							handleDirection(UIUtil.YMoveKind.UP);
						else if (character == 'j')
							handleDirection(UIUtil.YMoveKind.DOWN);
					}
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
			private boolean handleDirection(UIUtil.YMoveKind mk) {
				if (focusColor != null && buttonsBorderColor != null && 0 <= focusIndex) {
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
							Global.errLog(Tags.MENUS, "Cannot switch focused button from " + oldFocus + " to "
									+ focusIndex + ", because there are no children actors. This is a bug.");
							return false;
						} else {
							if (oldFocus < children.size && focusIndex < children.size) {
								/* Can do it */
								focusIndex = newFocus;
								/* Unfocus */
								/*
								 * No matrix, means this is broken if this
								 * happens during stage.act() caused by a move.
								 * If you do that, well, you're on your own.
								 */
								drawMarginsAroundButton(children.items[oldFocus], buttonsBorderColor, null);
								drawMarginsAroundButton(children.items[newFocus], focusColor, null);
								displayChanged();
								return true;
							} else {
								Global.errLog(Tags.MENUS,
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
	 * A callback done when the menu needs to be redrawn, because the focused
	 * button changed.
	 */
	protected void displayChanged() {
		/* Subclassers may override */
	}

	/**
	 * @param buttonIndex
	 * @param ics
	 * @return The text, and the shortcut, if any.
	 */
	protected String computeText(int buttonIndex, IColoredString<T> ics) {
		final String result;
		if (markup == null || (doNotBind != null && doNotBind.contains(buttonIndex)))
			/* Cannot/don't want a shortcut */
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

	protected void doLayout() {
		final float width = group.getWidth();

		if (width <= 0)
			/* Not set */
			return;

		final float height = group.getHeight();

		final int nbb = buttons.size();
		float requiredHeight = nbb * font.getLineHeight();
		requiredHeight += buttonBorder * 2 * nbb;

		final float pad;
		if (requiredHeight <= height)
			/* Can display everything */
			pad = (height - requiredHeight) / (nbb + 1);
		else
			pad = (buttonBorder * 2) + paddingWhenScrolling;

		group.padTop(pad);
		group.space(pad);
		group.padBottom(pad);
	}

	protected void drawMarginsAroundButton(Actor a, T color, /* @Nullable */Matrix4 transformMatrix) {
		if (color == null)
			return;
		final ShapeRenderer sr = getRenderer();
		if (transformMatrix != null)
			sr.setTransformMatrix(transformMatrix);
		UIUtil.drawMarginsAround(sr, a.getX(), a.getY(), a.getWidth(), a.getHeight(), buttonBorder, color,
				cornerStyle, 1f, 1f);
	}

	protected ShapeRenderer buildRenderer() {
		return new ShapeRenderer();
	}

	/**
	 * This method must be called after {@link #prepare()}.
	 * 
	 * @param buttonIndex
	 * @param listener
	 *            The listener to add
	 */
	private void addListener(int buttonIndex, EventListener listener) {
		final SnapshotArray<Actor> children = this.group.getChildren();
		if (children.size <= buttonIndex) {
			Global.errLog(SquidTags.LAYOUT,
					getClass().getSimpleName() + ": no such button index: " + buttonIndex);
			return;
		}
		final Actor actor = children.items[buttonIndex];
		actor.addListener(listener);
	}

	private ShapeRenderer getRenderer() {
		if (renderer == null)
			renderer = buildRenderer();
		return renderer;
	}

}
