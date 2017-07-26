package com.hgames.gdx.closed.panel.textandchoices;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.BitmapFontCache;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.HorizontalGroup;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.Global;
import com.hgames.core.Tags;
import com.hgames.core.Utils;
import com.hgames.core.panel.SkeletalButtonsMenu;
import com.hgames.gdx.closed.actor.HInMenuButton;
import com.hgames.gdx.closed.actor.TextActor;
import com.hgames.gdx.closed.input.ButtonsListInputListener;
import com.hgames.gdx.closed.input.ScrollPaneInputListener;
import com.hgames.gdx.closed.panel.HPanel;
import com.hgames.gdx.closed.panel.HTextPanel;
import com.hgames.gdx.closed.panel.IPanelWithBorder;

import squidpony.SquidTags;
import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.TextPanel;
import squidpony.squidgrid.gui.gdx.UIUtil;

/**
 * @author smelC
 * 
 * @see ScrollPane
 */
public abstract class HTextAndChoicesPanel<T extends Color> extends IPanelWithBorder.Skeleton<T>
		implements HPanel {

	protected BitmapFont font;

	protected final SkeletalButtonsMenu<T> buttonsHelper;

	/** The text to display */
	protected List<IColoredString<T>> text;

	protected final ScrollPane scrollPane;

	protected final Group textAndButtonsGroup;

	/*
	 * If this type is changed, so should the value assigned to verticalMenu
	 * below.
	 */
	protected final HorizontalGroup buttonsGroup;

	/**
	 * The actor whose size is adjusted to the text. When scrolling is required,
	 * it is bigger than {@link #scrollPane}.
	 */
	protected final Actor textActor;

	protected boolean yScrolling;

	private boolean capturesInput = true;

	/**
	 * The text to display MUST be set later on with
	 * {@link #init(float, float, boolean, List, List)}.
	 * 
	 * @param markup
	 *            An optional way to compute markup.
	 * @param font
	 *            The font to use.
	 */
	public HTextAndChoicesPanel(/* @Nullable */IMarkup<T> markup, BitmapFont font) {
		this.buttonsHelper = new SkeletalButtonsMenu<T>(markup);
		this.buttonsHelper.verticalMenu = false;
		this.font = font;
		if (markup != null)
			font.getData().markupEnabled |= true;
		this.textAndButtonsGroup = new Group();
		// February 14th 2017: I think this would be better if
		// done with FixedWidthTextActor. Think about it
		// when writing a new panel like this one.
		this.textActor = new TextActor<T>(font) {
			@Override
			protected T getBackgroundColor() {
				return HTextAndChoicesPanel.this.backgroundColor;
			}

			@Override
			protected float getTextHeight() {
				return HTextAndChoicesPanel.this.scrollPane.getHeight();
			}

			@Override
			protected float getScrollY() {
				return HTextAndChoicesPanel.this.scrollPane.getScrollY();
			}

			@Override
			protected List<String> getTypesetText() {
				return HTextAndChoicesPanel.this.getTypesetText();
			}
		};
		this.buttonsGroup = new HorizontalGroup();
		this.textAndButtonsGroup.addActor(textActor);
		this.textAndButtonsGroup.addActor(buttonsGroup);
		this.scrollPane = new ScrollPane(textAndButtonsGroup);
		this.scrollPane.addListener(new ScrollPaneInputListener(scrollPane, buttonsGroup));
	}

	/**
	 * This method sets the sizes of {@link #scrollPane} and {@link #textActor}.
	 * This method MUST be called before rendering.
	 * 
	 * @param maxHeight
	 *            The maximum height that the scrollpane can take (equal or
	 *            smaller than the height of the text actor).
	 * @param width
	 *            The width of the scrollpane and the text actor.
	 * @param textToPut
	 */
	public void init(float width, float maxHeight, boolean stretchVertically,
			List<? extends IColoredString<T>> textToPut, List<? extends IColoredString<T>> buttons) {
		this.text = new ArrayList<IColoredString<T>>(textToPut);
		buttonsHelper.setButtons(new ArrayList<IColoredString<T>>(buttons));

		scrollPane.setWidth(width);

		textActor.setWidth(width);
		textAndButtonsGroup.setWidth(width);

		if (font == null)
			throw new NullPointerException(
					"The font should be set before calling " + TextPanel.class.getSimpleName() + "::init");

		float totalHeight = 0;

		/* Compute size of text */

		final BitmapFontCache cache = font.getCache();
		{
			final List<String> toDisplay = getTypesetText();
			float totalTextHeight = -font.getDescent();
			assert 0 <= totalTextHeight;
			for (String s : toDisplay) {
				cache.clear();
				/*
				 * This doesn't draw to screen, but does the typesetting
				 * computation
				 */
				final GlyphLayout layout = cache.addText(s, 0, 0, 0, s.length(), width, Align.left, true);
				totalTextHeight += layout.height;
			}
			cache.clear();

			totalHeight += Math.max(0, totalTextHeight);
		}

		/* Compute size of buttons */
		final float bheight;
		{
			bheight = font.getLineHeight() * 2;
			buttonsGroup.setHeight(bheight);
			totalHeight += bheight;

			final int bound = buttons.size();
			final List<HInMenuButton<T>> built = new ArrayList<HInMenuButton<T>>(bound);
			float widthConsumed = 0;
			for (int i = 0; i < bound; i++) {
				final int j = i;
				final IColoredString<T> buttonText = buttons.get(i);
				/* Do not consider focus */
				final IColoredString<T> vanilla = buttonsHelper.presentButton(buttonText, i, false);
				/* Consider focus */
				final String now = buttonsHelper
						.applyMarkup(buttonsHelper.presentButton(buttonText, i, true));
				final HInMenuButton<T> a = new HInMenuButton<T>(vanilla, now,
						new TextButtonStyle(null, null, null, font), i) {

					@Override
					public void recomputeText() {
						/* Maybe change, because of the focus */
						setText(buttonsHelper.applyMarkup(buttonsHelper.presentButton(buttonText, j, true)));
					}

					@Override
					protected T getInsideButtonBGColor() {
						return HTextAndChoicesPanel.this.buttonsHelper.insideButtonBGColor;
					}

					@Override
					protected ShapeRenderer getRenderer() {
						return HTextAndChoicesPanel.this.getRenderer();
					}

					@Override
					protected float getButtonMargin() {
						return HTextAndChoicesPanel.this.buttonsHelper.buttonBorder;
					}

					@Override
					protected int getFocusIndex() {
						return HTextAndChoicesPanel.this.buttonsHelper.focusIndex;
					}

					@Override
					protected T getFocusColor() {
						return HTextAndChoicesPanel.this.buttonsHelper.focusColor;
					}

					@Override
					protected T getButtonsMarginColor() {
						return HTextAndChoicesPanel.this.buttonsHelper.buttonsBorderColor;
					}

					@Override
					protected void drawMarginsAroundButton(T marginColor, Matrix4 transformMatrix) {
						HTextAndChoicesPanel.this.drawMarginsAroundButton(this, marginColor, transformMatrix);
					}
				};
				built.add(a);
				buttonsGroup.addActor(a);
				installButtonListener(a, i);

				cache.clear();
				/*
				 * This doesn't draw to screen, but does the typesetting
				 * computation
				 */
				final GlyphLayout layout = cache.addText(now, 0, 0, 0, now.length(), width, Align.center,
						/* do not wrap */ false);
				widthConsumed += layout.width;
			}
			if (widthConsumed <= width) {
				final float remainingWidth = width - widthConsumed;
				final float inBetweenButtons = remainingWidth / (bound + 1);
				// buttonsGroup.align(Align.center);
				buttonsGroup.space(inBetweenButtons);
				buttonsGroup.padLeft(inBetweenButtons);
				buttonsGroup.padRight(inBetweenButtons);
			} else {
				Global.errLog(SquidTags.LAYOUT,
						"Cannot layout instance of " + getClass().getSimpleName() + " well");
				/* It'll look bad */
				buttonsGroup.space(0);
			}
			installButtonsGroupListener(built);
		}

		final float textAndButtonsHeight;
		if (totalHeight < maxHeight)
			/*
			 * If the widget doesn't consume all height: if 'stretchVertically'
			 * is set, make it stretch.
			 */
			textAndButtonsHeight = stretchVertically ? maxHeight : totalHeight;
		else
			textAndButtonsHeight = totalHeight;
		textActor.setHeight(Math.max(0, textAndButtonsHeight - bheight));
		final boolean yscroll = maxHeight < textAndButtonsHeight;
		scrollPane.setHeight(/* Maybe not the entire height */ Math.min(textAndButtonsHeight, maxHeight));

		yScrollingCallback(yscroll);
	}

	@Override
	public void drawBorder(Batch batch) {
		HTextPanel.drawBorder(this, batch);
	}

	public /* @Nullable */ List<String> getTypesetText() {
		return Utils.applyMarkup(text, buttonsHelper.markup);
	}

	@Override
	public ScrollPane getScrollPane() {
		return scrollPane;
	}

	@Override
	public final float getBorderSize() {
		return borderSize;
	}

	/** @return The font used, if set. */
	public /* @Nullable */ BitmapFont getFont() {
		return font;
	}

	@Override
	public PanelKind getPanelKind() {
		return PanelKind.OTHER;
	}

	@Override
	public Actor getActor() {
		return scrollPane;
	}

	@Override
	public boolean isActing() {
		return yScrolling;
	}

	@Override
	public boolean isInputCapturing() {
		return capturesInput;
	}

	public void setCapturesInput(boolean val) {
		this.capturesInput = val;
	}

	/**
	 * @param built
	 *            the total number of buttons
	 */
	protected void installButtonsGroupListener(final List<HInMenuButton<T>> built) {
		final int nbButtons = built.size();
		buttonsGroup.addListener(new ButtonsListInputListener<T>(font, buttonsHelper) {
			@Override
			protected void selectedButton(int idx) {
				HTextAndChoicesPanel.this.selectedButton0(idx);
			}

			@Override
			protected boolean isScrolling() {
				return false;
			}

			@Override
			protected ScrollPane getScrollPane() {
				return null;
			}

			@Override
			protected void displayChanged() {
				HTextAndChoicesPanel.this.displayChanged();
			}

			@Override
			protected void focusChanged(int old, int new_) {
				focus(old, false);
				focus(new_, true);
			}

			private void focus(int idx, @SuppressWarnings("unused") boolean focusOrUnfocus) {
				if (idx < 0)
					return;
				if (nbButtons <= idx) {
					Global.errLog(Tags.MENUS,
							"Invalid button index in " + getClass().getSimpleName() + ": " + idx);
					return;
				}

				final HInMenuButton<T> button = built.get(idx);
				button.recomputeText();
			}
		});
	}

	protected void installButtonListener(TextButton a, final int i) {
		a.addListener(new InputListener() {
			@Override
			public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
				/* To receive touchUp */
				return true;
			}

			@Override
			public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
				if (pointer == Buttons.LEFT)
					selectedButton0(i);
			}

			@Override
			public boolean keyDown(InputEvent event, int keycode) {
				/* To receive keyUp */
				return true;
			}

			@Override
			public boolean keyUp(InputEvent event, int keycode) {
				if (Keys.ENTER == keycode) {
					selectedButton0(i);
					return true;
				} else
					return false;
			}
		});
	}

	private void selectedButton0(int buttonIndex) {
		if (buttonIndex < 0 || buttonsHelper.getButtons().size() <= buttonIndex) {
			Global.errLog(Tags.MENUS,
					"Invalid button index in " + getClass().getSimpleName() + ": " + buttonIndex);
			return;
		}

		if (buttonsHelper.doNotBind != null && buttonsHelper.doNotBind.contains(buttonIndex))
			/* Button does nothing */
			return;

		selectedButton(buttonIndex);
	}

	/*
	 * This method should not be called directly in this class, call
	 * selectedButton0 instead.
	 */
	protected abstract void selectedButton(int buttonIndex);

	/**
	 * Callback done when there is something to redraw.
	 */
	protected void displayChanged() {
		Gdx.graphics.requestRendering();
	}

	/**
	 * Callback done to do stuff according to whether y-scrolling is required
	 * 
	 * @param required
	 *            Whether y scrolling is required.
	 */
	protected void yScrollingCallback(boolean required) {
		if (required) {
			/* Disable borders, they don't mix well with scrollbars */
			borderSize = 0;
			scrollPane.setFadeScrollBars(false);
			scrollPane.setForceScroll(false, true);
		}
	}

	protected void drawMarginsAroundButton(Actor a, T color, /* @Nullable */Matrix4 transformMatrix) {
		if (color == null || buttonsHelper.buttonBorder == 0)
			return;
		final ShapeRenderer sr = getRenderer();
		if (transformMatrix != null)
			sr.setTransformMatrix(transformMatrix);
		UIUtil.drawMarginsAround(sr, a.getX(), a.getY(), a.getWidth(), a.getHeight(),
				buttonsHelper.buttonBorder, color, borderStyle, 1f, 1f);
	}

}
