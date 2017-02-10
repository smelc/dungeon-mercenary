package com.hgames.gdx.dm.panel;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane.ScrollPaneStyle;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.hgames.core.dm.SerifFontUser;
import com.hgames.core.dm.SizeManager;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.color.HColorCenter.Component;
import com.hgames.gdx.dm.GDXGame;
import com.hgames.gdx.dm.HAssetManager;
import com.hgames.gdx.dm.HAssetManager.TextureKind;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.GDXMarkup;
import squidpony.squidgrid.gui.gdx.TextPanel;

/**
 * The subtype of {@link TextPanel} that I should always use.
 * 
 * @author smelC
 */
public class ConcreteTextPanel extends HTextPanel<Color> implements HPanel {

	public final boolean stretchVertically;
	private final PanelKind panelKind;

	/* The alpha to set, if acting. Or something negative if not acting. */
	public float alpha = -1;

	protected static final float BIG_RATIO = 0.9f;
	protected static final float SMALL_RATIO = 0.66f;

	public ConcreteTextPanel(HAssetManager ham, SizeManager szm, HColorCenter<Color> hcc,
			BitmapFont serifFont, boolean stretchVertically, PanelKind pk) {
		this(ham, szm.cellPixelsWidth, szm.cellPixelsHeight, hcc, serifFont, stretchVertically, pk);
	}

	public ConcreteTextPanel(HAssetManager ham, int cellWidth, int cellHeight, HColorCenter<Color> hcc,
			BitmapFont serifFont, boolean stretchVertically, PanelKind pk) {
		super(new GDXMarkup(), serifFont);

		this.stretchVertically = stretchVertically;
		this.panelKind = pk;

		/* CH: I believe the comment below is erroneous */
		this.backgroundColor = /* Done with a Texture */ null;
		this.borderColor = hcc.getActionPanelBorderColor();
		this.borderSize = cellWidth / 4;

		installScrollPaneStyle(ham, scrollPane, cellWidth, cellHeight);
	}

	public ConcreteTextPanel(GDXGame game, boolean stretchVertically, PanelKind pk) {
		this(game.gameScreen.getAssetManager(), game.getSizeManager(), game.getColorCenter(),
				game.getSerifFont(SerifFontUser.TEXT_PANEL), stretchVertically, pk);
	}

	public void init(GDXGame game, List<IColoredString<Color>> text) {
		final SizeManager szm = game.getSizeManager();
		super.init(desiredWidth(szm), desiredMaxHeight(szm), stretchVertically, text);
	}

	@Override
	/*
	 * To forbid redefinition. You shouldn't only call it if you're doing a
	 * fullscreen panel.
	 */
	public final void init(float width, float maxHeight, boolean stretchVertically,
			Collection<? extends IColoredString<Color>> text) {
		super.init(width, maxHeight, stretchVertically, text);
	}

	@Override
	protected void yScrollingCallback(boolean required) {
		super.yScrollingCallback(required);

		if (!required) {
			/* No margin required */
			scrollPane.getStyle().background.setRightWidth(0f);
		}
	}

	@Override
	public final PanelKind getPanelKind() {
		return panelKind;
	}

	@Override
	public Actor getActor() {
		return scrollPane;
	}

	@Override
	public final float getBorderSize() {
		return borderSize;
	}

	public void act(HColorCenter<Color> hcc) {
		if (scrollPane == null || alpha < 0)
			return;

		if (backgroundColor != null)
			backgroundColor = setAlpha(hcc, backgroundColor, alpha);
		if (borderColor != null)
			borderColor = setAlpha(hcc, borderColor, alpha);
		final List<IColoredString<Color>> save = text;
		this.text = new ArrayList<IColoredString<Color>>(save.size());
		for (IColoredString<Color> ics : save)
			this.text.add(setAlpha(hcc, ics, alpha));
	}

	@Override
	public final boolean isActing() {
		/*
		 * Overapproximation. Computing whether a ScrollPane is acting is tricky
		 * (see ScrollPane::draw)
		 */
		return scrollPane != null;
	}

	public static float desiredWidth(SizeManager szm) {
		final float mapMaxWidth = szm.mapMaximumVisibleHorizontalPixels;
		final float widthMult = szm.wide ? SMALL_RATIO : BIG_RATIO;
		return mapMaxWidth * widthMult;
	}

	public static float desiredMaxHeight(final SizeManager szm) {
		final float mapHeight = szm.mapMaximumVisibleVerticalPixels;
		final float heightMult = szm.wide ? BIG_RATIO : SMALL_RATIO;
		final float maxHeight = mapHeight * heightMult;
		return maxHeight;
	}

	public static void installScrollPaneStyle(HAssetManager ham, ScrollPane scrollPane, int cellWidth,
			int cellHeight) {
		final Drawable background = getDrawable(ham, cellWidth, cellHeight, TextureKind.PANELBG);
		final Drawable hScroll = getDrawable(ham, cellWidth, cellHeight, TextureKind.HSCROLL);
		final Drawable hScrollKnob = getDrawable(ham, cellWidth, cellHeight, TextureKind.HSCROLLKNOB);
		final Drawable vScroll = getDrawable(ham, cellWidth, cellHeight, TextureKind.VSCROLL);
		final Drawable vScrollKnob = getDrawable(ham, cellWidth, cellHeight, TextureKind.VSCROLLKNOB);
		scrollPane.setStyle(new ScrollPaneStyle(background, hScroll, hScrollKnob, vScroll, vScrollKnob));
	}

	public static float getScrollbarSize(/* @Nullable */ ScrollPane scrollPane, boolean horizontal,
			boolean width) {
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

	private static Drawable getDrawable(HAssetManager ham, int cellWidth, int cellHeight, TextureKind tk) {
		final Drawable drawable = ham.getDrawable(tk);
		switch (tk) {
		case HSCROLL:
		case HSCROLLKNOB:
			drawable.setMinHeight(cellHeight / 2);
			drawable.setMinWidth(cellWidth / 4);
			break;
		case PANELBG:
			/* Reset to 0 in init if yscrolling isn't required */
			drawable.setRightWidth(-(cellWidth / 2));
			break;
		case VSCROLL:
		case VSCROLLKNOB:
			drawable.setMinHeight(cellHeight / 4);
			drawable.setMinWidth(cellWidth / 2);
			break;
		}
		return drawable;
	}

	private static IColoredString<Color> setAlpha(HColorCenter<Color> hcc, IColoredString<Color> ics,
			float alpha) {
		final IColoredString.Impl<Color> result = IColoredString.Impl.create();
		for (final IColoredString.Bucket<Color> bucket : ics) {
			final Color base = bucket.getColor();
			if (base == null)
				/* Cannot change */
				result.append(bucket);
			else {
				result.append(bucket.getText(), setAlpha(hcc, base, alpha));
			}

		}
		return result;
	}

	private static Color setAlpha(HColorCenter<Color> hcc, Color c, float alpha) {
		return hcc.set(c, Component.ALPHA, alpha);
	}
}
