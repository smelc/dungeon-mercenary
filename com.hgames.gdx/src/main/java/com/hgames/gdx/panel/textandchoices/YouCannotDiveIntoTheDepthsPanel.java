package com.hgames.gdx.panel.textandchoices;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;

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
