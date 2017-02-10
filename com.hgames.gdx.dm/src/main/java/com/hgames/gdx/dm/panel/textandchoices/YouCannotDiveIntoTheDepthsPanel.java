package com.hgames.gdx.dm.panel.textandchoices;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.gdx.dm.GDXGame;

import squidpony.ColoredStringList;

/**
 * @author smelC
 */
public class YouCannotDiveIntoTheDepthsPanel extends AffirmationPanel {

	public YouCannotDiveIntoTheDepthsPanel(GDXGame game, BitmapFont font) {
		super(game, font);

		final ColoredStringList<Color> text = ColoredStringList.create();
		text.addText(game.getGlobal().messages.youCannotDiveIntoTheDepthsItWouldKillYou());

		init(false, text);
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
