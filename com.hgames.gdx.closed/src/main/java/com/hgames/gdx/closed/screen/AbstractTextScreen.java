package com.hgames.gdx.closed.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;

/**
 * A screen that displays text with a label.
 * 
 * @author smelC
 */
public abstract class AbstractTextScreen<I extends ILevelIdentifier, T extends Color>
		extends AbstractActorScreen<I, T> {

	protected AbstractTextScreen(ScreenInput<I, T> si) {
		super(si);
	}

	@Override
	protected Label buildMaster() {
		final BitmapFont font = getPanelBuilder().getFontSafely(false, getCellSize());
		final IColoredString<Color> text = buildText();
		final LabelStyle sty = new LabelStyle(font, null);
		sty.background = getBackground();
		@SuppressWarnings("unchecked")
		final IMarkup<Color> m = (IMarkup<Color>) getMarkup();
		final Label result = new Label(text.presentWithMarkup(m), sty);
		result.setWrap(true);
		final ScreenSizeManager ssm = getScreenSizeManager();
		result.setWidth(ssm.screenWidth);
		return result;
	}

	protected abstract IColoredString<Color> buildText();

	/* Subclassers may override */
	protected BitmapFont getFont() {
		return getPanelBuilder().getFontSafely(false, getCellSize());
	}

}
