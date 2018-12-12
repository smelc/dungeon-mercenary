package com.hgames.gdx.closed;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane.ScrollPaneStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.hgames.core.SizeManager;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.HAssetManager.NinePatchFlavor;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;

/**
 * Various static methods for UI.
 * 
 * @author smelC
 */
public final class UI {

	public static LabelStyle clone(LabelStyle sty) {
		return new LabelStyle(sty);
	}

	/**
	 * @param actor
	 * @param panelKind
	 *            {@code actor}'s identifier
	 * @return A table bordering {@code actor}
	 */
	public static Table createBorderer(HAssetManager ham, Actor actor, NinePatchFlavor ninePatchFlavor) {
		final Table borderer = new Table();
		borderer.setBackground(ham.getButtonNinePatch(ninePatchFlavor));
		borderer.add(actor);
		// Yep required (try a small screen and an item with runics)
		borderer.layout();
		return borderer;
	}

	/**
	 * @param ham
	 * @param cellWidth
	 *            Required if tk is not {@link TextureKind#PANELBG}
	 * @param cellHeight
	 *            Required if tk is not {@link TextureKind#PANELBG}
	 * @param tk
	 */
	public static Drawable getDrawable(HAssetManager ham, int cellWidth, int cellHeight, TextureKind tk) {
		final Drawable drawable = ham.getDrawable(tk);
		switch (tk) {
		case BRACKET_LEFT:
		case BRACKET_LEFT_DISABLED:
		case BRACKET_RIGHT:
		case BRACKET_RIGHT_DISABLED:
		case CROSS:
		case MAIN_BANNER:
		case PANELBG:
		case PIXMAP:
			break;
		case HSCROLL:
		case HSCROLLKNOB:
			// drawable.setMinHeight(cellHeight / 2);
			// drawable.setMinWidth(cellWidth / 4);
			break;
		case VSCROLL:
		case VSCROLLKNOB:
			// drawable.setMinHeight(cellHeight / 4);
			// drawable.setMinWidth(cellWidth / 2);
			break;
		}
		return drawable;
	}

	public static float getScrollbarSize(/* @Nullable */ ScrollPane scrollPane, boolean horizontal, boolean width) {
		if (scrollPane == null)
			return 0f;
		final ScrollPaneStyle style = scrollPane.getStyle();
		if (style == null)
			return 0f;
		final Drawable d = horizontal ? style.hScroll : style.vScroll;
		final Drawable knob = horizontal ? style.hScrollKnob : style.vScrollKnob;

		final float one;
		if (d == null)
			one = -1f;
		else
			one = width ? d.getMinWidth() : d.getMinHeight();

		final float two;
		if (knob == null)
			two = -1f;
		else
			two = width ? d.getMinWidth() : d.getMinHeight();

		return Math.max(one == -1f ? 0 : one, two == -1f ? 0 : two);
	}

	public static void installScrollPaneStyle(GDXGame<?> game, ScrollPane scrollPane) {
		final SizeManager szm = game.getSizeManager();
		installScrollPaneStyle(game.gameScreen.getAssetManager(), scrollPane, szm.cellPixelsWidth,
				szm.cellPixelsHeight);
	}

	public static void installScrollPaneStyle(HAssetManager ham, ScrollPane scrollPane, int cellWidth, int cellHeight) {
		// FIXME CH Should be useless, the wrapped widget should do it
		final Drawable background = getDrawable(ham, cellWidth, cellHeight, TextureKind.PANELBG);
		final Drawable hScroll = getDrawable(ham, cellWidth, cellHeight, TextureKind.HSCROLL);
		final Drawable hScrollKnob = getDrawable(ham, cellWidth, cellHeight, TextureKind.HSCROLLKNOB);
		final Drawable vScroll = getDrawable(ham, cellWidth, cellHeight, TextureKind.VSCROLL);
		final Drawable vScrollKnob = getDrawable(ham, cellWidth, cellHeight, TextureKind.VSCROLLKNOB);
		scrollPane.setStyle(new ScrollPaneStyle(background, hScroll, hScrollKnob, vScroll, vScrollKnob));
	}

	public static Label newLabel(BitmapFont font, String string) {
		return newLabel(font, string, null);
	}

	public static Label newLabel(BitmapFont font, String string, /*@Nullable*/ Color color) {
		final LabelStyle lsty = new LabelStyle(font, null);
		final Label result = new Label(string, lsty);
		if (color != null) result.setColor(color);
		return result;
	}

	public static Label newLabel(BitmapFont font, IMarkup<? super Color> markup, String string,
			/* @Nullable */ Color color) {
		if (color == null)
			return newLabel(font, string);
		final LabelStyle lsty = new LabelStyle(font, null);
		return new Label(markup.getMarkup(color) + string + markup.closeMarkup(), lsty);
	}

	public static <T> Label newLabel(BitmapFont font, IMarkup<? super T> markup, IColoredString<T> text) {
		final LabelStyle lsty = new LabelStyle(font, null);
		return new Label(text.presentWithMarkup(markup), lsty);
	}


}
