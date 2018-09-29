package com.hgames.gdx.closed.panel.descriptions;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.core.SerifFontUser;
import com.hgames.gdx.closed.GDXGame;

class DescriptionPanelStyle {

	public final BitmapFont textFont;
	public final BitmapFont titleFont;

	private DescriptionPanelStyle(BitmapFont titleFont, BitmapFont textFont) {
		this.titleFont = titleFont;
		this.textFont = textFont;
	}

	public void enableMarkup() {
		textFont.getData().markupEnabled |= true;
		titleFont.getData().markupEnabled |= true;
	}

	static DescriptionPanelStyle create(GDXGame<?> game) {
		final BitmapFont textFont = game.getSerifFont(SerifFontUser.TEXT_PANEL);
		return new DescriptionPanelStyle(textFont, textFont);
	}

}