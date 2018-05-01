package com.hgames.gdx.closed.panel.textandchoices;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.core.Global;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;

/**
 * @author smelC
 */
public class YouCannotDiveIntoTheDepthsPanel<I extends ILevelIdentifier> extends AffirmationPanel<I> {

	public YouCannotDiveIntoTheDepthsPanel(GDXGame<I> game, BitmapFont font) {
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
