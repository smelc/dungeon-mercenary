package com.hgames.gdx.closed.panel.textandchoices;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.core.Global;
import com.hgames.core.Tags;
import com.hgames.gdx.closed.GDXGame;

import squidpony.ColoredStringList;

/**
 * @author smelC
 */
public class YouCannotDiveIntoTheDepthsPanel extends AffirmationPanel {

	public YouCannotDiveIntoTheDepthsPanel(GDXGame game, BitmapFont font) {
		super(game, font);

		final ColoredStringList<Color> textList = ColoredStringList.create();
		textList.addText(game.getGlobal().messages.youCannotDiveIntoTheDepthsItWouldKillYou());

		init(false, textList);
	}

	@Override
	protected void ok() {
		Global.infoLog(Tags.MENUS, "Received OK to 'Jump through chasm' question");
		cancel();
	}

	@Override
	protected void cancel() {
		game.getMenusManager().closeAnyMenu();
	}

}
