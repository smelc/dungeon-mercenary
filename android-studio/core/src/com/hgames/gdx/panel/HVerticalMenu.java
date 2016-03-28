package com.hgames.gdx.panel;

import java.util.HashMap;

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
import com.hgames.shared.panel.SkeletalMenu;

import squidpony.SquidTags;
import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.UIUtil;
import squidpony.squidgrid.gui.gdx.UIUtil.CornerStyle;

/**
 * @author smelC
 */
public abstract class HVerticalMenu<T extends Color> extends SkeletalMenu<T> {

	/** Should be set before calling {@link #prepare()}. */
	public /* @Nullable */ BitmapFont font;

	protected final ScrollPane scrollPane;
	protected final VerticalGroup group;

	/**
	 * The style to use for the buttons' corners. Do not set to {@code null}.
	 */
	public CornerStyle cornerStyle = CornerStyle.ROUNDED;

	private /* @Nullable */ ShapeRenderer renderer;

	public HVerticalMenu(/* @Nullable */ BitmapFont font, /* @Nullable */ IMarkup<T> markup) {
		super(markup);

		this.font = font;

		this.group = new VerticalGroup();
		this.scrollPane = new ScrollPane(group);

		this.yMarginOffset = font == null ? 0 : font.getDescent();
	}

	@Override
	public int addButton(IColoredString<T> ics) {
		this.buttons.add(ics);
		return this.buttons.size() - 1;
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
					if (buttonsMarginColor != null && 0 < buttonMargin) {
						if (renderer == null)
							renderer = buildRenderer();
						UIUtil.drawMarginsAround(renderer, getX(), getY() + yMarginOffset, getWidth(),
								getHeight(), buttonMargin, buttonsMarginColor, cornerStyle, 1f, 1f);
					}
					batch.begin();
					super.draw(batch, parentAlpha);
				}
			};
			this.group.addActor(a);
		}

		this.group.addListener(new InputListener() {
			@Override
			public boolean keyTyped(InputEvent event, char character) {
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

	protected boolean canBeShortcut(char c) {
		final char lc = Character.toLowerCase(c);
		if (unbindable != null && unbindable.contains(lc))
			return false;
		return Character.isLetter(lc);
	}

	protected float getFontHeight() {
		return font.getLineHeight();
	}

	protected ShapeRenderer buildRenderer() {
		return new ShapeRenderer();
	}
}
