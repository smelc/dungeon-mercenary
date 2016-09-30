package com.hgames.gdx.panel;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.BitmapFont.BitmapFontData;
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
import com.hgames.gdx.input.ButtonsListInputListener;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.panel.SkeletalButtonsMenu;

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
public abstract class TightTextMenu<T extends Color> extends SkeletalButtonsMenu<T>
		implements IPanelWithBorder<T> {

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
				for (IColoredString<T> button : buttons) {
					final String toDisplay = applyMarkup(presentButton(button, i, true));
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

		this.scrollPane.addListener(new ButtonsListInputListener<T>(font, this) {
			@Override
			protected void selectedButton(int idx) {
				TightTextMenu.this.selectedButton(idx);
			}

			@Override
			protected boolean isScrolling() {
				return TightTextMenu.this.yScrolling;
			}

			@Override
			protected ScrollPane getScrollPane() {
				return TightTextMenu.this.scrollPane;
			}

			@Override
			protected void displayChanged() {
				TightTextMenu.this.displayChanged();
			}

			@Override
			protected void focusChanged(int old, int new_) {
				/*
				 * Nothing to do here, focus changed is handled by drawing the
				 * border differently
				 */
			}
		});

		this.textActor.addListener(new InputListener() {

			@Override
			public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
				/* We want to receive touchUp */
				return true;
			}

			@Override
			public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
				final float fbuttonIndex = y / font.getData().lineHeight;
				final int buttonIndex = MathUtils.floor(fbuttonIndex);
				if (Global.DEBUG)
					Global.log(Tags.MENUS, "buttonIndex: " + buttonIndex, false);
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
				/* Data is valid */
				if (doNotBind != null && doNotBind.contains(realIndex))
					return;
				/* Callback is authorized. Let's do it. */
				selectedButton(realIndex);
				return;
			}

		});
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
				final String toDisplay = applyMarkup(presentButton(button, buttonIdx, false));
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
		HTextPanel.drawBorder(this, batch);
	}

	/**
	 * @return The {@link ScrollPane} containing {@link #getTextActor()}.
	 */
	@Override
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

	@Override
	public float getBorderSize() {
		return borderSize;
	}

	@Override
	public T getBorderColor() {
		return borderColor;
	}

	@Override
	public CornerStyle getBorderStyle() {
		return borderStyle;
	}

	/**
	 * @return The renderer to use.
	 */
	@Override
	public ShapeRenderer getRenderer() {
		if (renderer == null)
			renderer = new ShapeRenderer();
		return renderer;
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
	protected void displayChanged() {
		Gdx.graphics.requestRendering();
	}

	@Override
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

}
