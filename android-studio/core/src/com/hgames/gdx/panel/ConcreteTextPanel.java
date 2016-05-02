package com.hgames.gdx.panel;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane.ScrollPaneStyle;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.HAssetManager;
import com.hgames.gdx.HAssetManager.TextureKind;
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

	public ConcreteTextPanel(GDXGame game) {
		super(new GDXMarkup(), null);

		final HColorCenter<Color> hcc = game.getColorCenter();

		/* Done with a Texture */
		this.backgroundColor = null; // hcc.getActionPanelBackgroundColor();
		this.borderColor = hcc.getActionPanelBorderColor();
		this.borderSize = game.getSizeManager().cellWidth / 4;

		setFont(game.getSerifFont());

		final Drawable background = getDrawable(game, TextureKind.PANELBG);
		final Drawable hScroll = getDrawable(game, TextureKind.HSCROLL);
		final Drawable hScrollKnob = getDrawable(game, TextureKind.HSCROLLKNOB);
		final Drawable vScroll = getDrawable(game, TextureKind.VSCROLL);
		final Drawable vScrollKnob = getDrawable(game, TextureKind.VSCROLLKNOB);
		scrollPane.setStyle(new ScrollPaneStyle(background, hScroll, hScrollKnob, vScroll, vScrollKnob));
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

		super.init(width, maxHeight, text);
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

	private static Drawable getDrawable(GDXGame game, TextureKind tk) {
		final HAssetManager ham = game.gameScreen.assetManager;
		final Drawable drawable = ham.getDrawable(tk);
		final SizeManager szm = game.getSizeManager();
		final int width = szm.cellWidth;
		final int height = szm.cellHeight;
		switch (tk) {
		case HSCROLL:
		case HSCROLLKNOB:
			drawable.setMinHeight(height / 2);
			drawable.setMinWidth(width / 4);
			break;
		case PANELBG:
			/* Reset to 0 in init if yscrolling isn't required */
			drawable.setRightWidth(-(width / 2));
			break;
		case VSCROLL:
		case VSCROLLKNOB:
			drawable.setMinHeight(height / 4);
			drawable.setMinWidth(width / 2);
			break;
		}
		return drawable;
	}

}
