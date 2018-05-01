package com.hgames.gdx.closed.panel.textandchoices;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.core.Global;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.squidgrid.Direction;

/**
 * @author smelC
 */
public class DiveIntoTheDepthsQuestionPanel<I extends ILevelIdentifier> extends YesNoPanel<I> {

	protected final IAnimate jumper;
	protected final Direction jumpingDir;

	public DiveIntoTheDepthsQuestionPanel(GDXGame<I> game, BitmapFont font, IAnimate animate, Direction dir) {
		super(game, font);

		this.jumper = animate;
		this.jumpingDir = dir;

		final ColoredStringList<Color> textList = ColoredStringList.create();
		textList.addText(game.getGlobal().messages.diveIntoTheDepthsQuestion());

		init(false, textList);
	}

	@Override
	protected void yes() {
		Global.infoLog(Tags.MENUS, "Received YES to 'Jump through chasm' question");
		game.getMenusManager().closeAnyMenu();
		game.getMoveService().jumpToNextLevel(jumper, jumper.toCoord().translate(jumpingDir));
	}

	@Override
	protected void no() {
		Global.infoLog(Tags.MENUS, "Received NO to 'Jump through chasm' question");
		game.getMenusManager().closeAnyMenu();
	}

}
