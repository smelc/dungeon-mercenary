package com.hgames.gdx.panel.textandchoices;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.gridelement.IAnimateElement;

import squidpony.ColoredStringList;
import squidpony.squidgrid.Direction;

/**
 * @author smelC
 */
public class DiveIntoTheDepthsQuestionPanel extends YesNoPanel {

	protected final IAnimateElement jumper;
	protected final Direction jumpingDir;

	public DiveIntoTheDepthsQuestionPanel(GDXGame game, BitmapFont font, IAnimateElement animate,
			Direction dir) {
		super(game, font);

		this.jumper = animate;
		this.jumpingDir = dir;

		final ColoredStringList<Color> text = ColoredStringList.create();
		text.addText(game.getGlobal().messages.diveIntoTheDepthsQuestion());

		init(false, text);
	}

	@Override
	protected void yes() {
		Global.infoLog(Tags.MENUS, "Received YES to 'Jump through chasm' question");
		game.getMenusManager().closeAnyMenu();
		game.jumpToNextLevel(jumper, jumper.toCoord().translate(jumpingDir));
	}

	@Override
	protected void no() {
		Global.infoLog(Tags.MENUS, "Received NO to 'Jump through chasm' question");
		game.getMenusManager().closeAnyMenu();
	}

}
