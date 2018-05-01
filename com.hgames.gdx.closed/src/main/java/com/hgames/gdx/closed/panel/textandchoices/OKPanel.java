package com.hgames.gdx.closed.panel.textandchoices;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.core.Global;
import com.hgames.core.SerifFontUser;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * A panel with a single button that closes this panel upon being pressed.
 * 
 * @author smelC
 */
public final class OKPanel<I extends ILevelIdentifier> extends AffirmationPanel<I> {

	private OKPanel(GDXGame<I> game, BitmapFont font, List<? extends IColoredString<Color>> text) {
		super(game, font);
		init(false, text);
	}

	public OKPanel(GDXGame<I> game, List<? extends IColoredString<IColor>> text) {
		this(game, game.getSerifFont(SerifFontUser.TEXT_PANEL), game.getColorCenter().translate(text));
	}

	@Override
	protected void ok() {
		Global.infoLog(Tags.MENUS, "Received OK");
		cancel();
	}

	@Override
	protected void cancel() {
		game.getMenusManager().closeAnyMenu();
	}

}
