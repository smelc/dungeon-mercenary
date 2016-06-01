package com.hgames.gdx.panel;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane.ScrollPaneStyle;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.HAssetManager;
import com.hgames.gdx.HAssetManager.TextureKind;
import com.hgames.shared.SerifFontUser;
import com.hgames.shared.SizeManager;
import com.hgames.shared.color.HColorCenter;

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

	/** Value is conservative */
	public boolean hasYScrollBars = true;

	public ConcreteTextPanel(HAssetManager ham, SizeManager szm, HColorCenter<Color> hcc,
			BitmapFont serifFont, boolean stretchVertically) {
		this(ham, szm.cellWidth, szm.cellHeight, hcc, serifFont, stretchVertically);
	}

	public ConcreteTextPanel(HAssetManager ham, int cellWidth, int cellHeight, HColorCenter<Color> hcc,
			BitmapFont serifFont, boolean stretchVertically) {
		super(new GDXMarkup(), null);

		this.stretchVertically = stretchVertically;

		this.backgroundColor = /* Done with a Texture */ null;
		this.borderColor = hcc.getActionPanelBorderColor();
		this.borderSize = cellWidth / 4;

		setFont(serifFont);

		installScrollPaneStyle(ham, scrollPane, cellWidth, cellHeight);
	}

	public ConcreteTextPanel(GDXGame game, boolean stretchVertically) {
		this(game.gameScreen.assetManager, game.getSizeManager(), game.getColorCenter(),
				game.getSerifFont(SerifFontUser.TEXT_PANEL), stretchVertically);
	}

	public void init(GDXGame game, List<IColoredString<Color>> text) {
		final SizeManager szm = game.getSizeManager();

		final float mapWidth = szm.getVisibleHorizontalCellsOfMap() * szm.cellWidth;
		final float mapHeight = szm.getVisibleVerticalCellsOfMap() * szm.cellHeight;

		final float big = 0.9f;
		final float small = 0.66f;

		final float widthMult = szm.wide ? small : big;
		final float heightMult = szm.wide ? big : small;

		final float width = mapWidth * widthMult;
		final float maxHeight = mapHeight * heightMult;

		super.init(width, maxHeight, stretchVertically, text);
	}

	@Override
	protected void yScrollingCallback(boolean required) {
		this.hasYScrollBars = required;

		super.yScrollingCallback(required);

		if (!required) {
			/* No margin required */
			scrollPane.getStyle().background.setRightWidth(0f);
		}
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
	public final boolean isActing() {
		/*
		 * Overapproximation. Computing whether a ScrollPane is acting is tricky
		 * (see ScrollPane::draw)
		 */
		return scrollPane != null;
	}

	public float getScrollbarSize(boolean horizontal, boolean width) {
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

	public static void installScrollPaneStyle(HAssetManager ham, ScrollPane scrollPane, int cellWidth,
			int cellHeight) {
		final Drawable background = getDrawable(ham, cellWidth, cellHeight, TextureKind.PANELBG);
		final Drawable hScroll = getDrawable(ham, cellWidth, cellHeight, TextureKind.HSCROLL);
		final Drawable hScrollKnob = getDrawable(ham, cellWidth, cellHeight, TextureKind.HSCROLLKNOB);
		final Drawable vScroll = getDrawable(ham, cellWidth, cellHeight, TextureKind.VSCROLL);
		final Drawable vScrollKnob = getDrawable(ham, cellWidth, cellHeight, TextureKind.VSCROLLKNOB);
		scrollPane.setStyle(new ScrollPaneStyle(background, hScroll, hScrollKnob, vScroll, vScrollKnob));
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

}
