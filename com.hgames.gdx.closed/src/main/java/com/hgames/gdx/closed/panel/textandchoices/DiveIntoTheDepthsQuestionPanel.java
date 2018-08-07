package com.hgames.gdx.closed.panel.textandchoices;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.rhogue.Tags;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;

/**
 * @author smelC
 */
public class DiveIntoTheDepthsQuestionPanel extends com.hgames.gdx.closed.widget.YesNoPanel {

	protected final GDXGame<?> game;

	protected final IAnimate jumper;
	protected final Direction jumpingDir;

	public DiveIntoTheDepthsQuestionPanel(GDXGame<?> game, float width, IAnimate animate, Direction dir) {
		super(game, width, buildQuestion(game.getMessages()));

		this.game = game;
		this.jumper = animate;
		this.jumpingDir = dir;
	}

	@Override
	protected void back() {
		game.getMenusManager().closeAnyMenu();
	}

	@Override
	protected void no() {
		Global.infoLog(Tags.MENUS, "Received NO to 'Jump through chasm' question");
		game.getMenusManager().closeAnyMenu();
	}

	@Override
	protected void yes() {
		Global.infoLog(Tags.MENUS, "Received YES to 'Jump through chasm' question");
		game.getMenusManager().closeAnyMenu();
		game.getMoveService().jumpToNextLevel(jumper, jumper.toCoord().translate(jumpingDir));
	}

	private static List<? extends IColoredString<Color>> buildQuestion(IMessages msgs) {
		final ColoredStringList<Color> result = ColoredStringList.create();
		result.addText(msgs.diveIntoTheDepthsQuestion());
		return result;
	}

}
