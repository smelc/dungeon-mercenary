package com.hgames.gdx.closed.widget;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;

/**
 * A panel with only one button: OK.
 * 
 * @author smelC
 * 
 * @see YesNoPanel
 */
public class OKGamePanel extends OKPanel {

	private final GDXGame<?> game;

	public OKGamePanel(GDXGame<?> game, float width, List<? extends IColoredString<Color>> text) {
		super(game, width, text);
		this.game = game;
	}

	@Override
	protected final void back() {
		game.getMenusManager().closeAnyMenu();
	}

	@Override
	protected void ok() {
		Global.infoLog(Tags.MENUS, "Received OK");
		game.getMenusManager().closeAnyMenu();
	}

}
