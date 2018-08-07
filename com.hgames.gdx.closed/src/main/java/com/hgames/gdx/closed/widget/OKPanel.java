package com.hgames.gdx.closed.widget;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;

/**
 * A panel with only one button: OK.
 * 
 * @author smelC
 * 
 * @see YesNoPanel
 */
public class OKPanel extends TextAndChoicesPanel {

	protected final GDXGame<?> game;

	public OKPanel(GDXGame<?> game, float width, List<? extends IColoredString<Color>> text) {
		super(game, width, text, buildButton(game.getMessages()), 0);
		this.game = game;
	}

	@Override
	protected final void back() {
		game.getMenusManager().closeAnyMenu();
	}

	protected void ok() {
		Global.infoLog(Tags.MENUS, "Received OK");
		game.getMenusManager().closeAnyMenu();

	}

	@Override
	protected final void selectedButton(int idx) {
		switch (idx) {
		case 0:
			ok();
			return;
		default:
			Global.errLog(Tags.MENUS,
					"Unrecognized button index in instance of " + getClass().getSimpleName() + ": " + idx);
			return;
		}
	}

	private static List<? extends IColoredString<Color>> buildButton(IMessages msgs) {
		final List<IColoredString<Color>> result = Lists.newArrayListWithExpectedSize(1);
		result.add(IColoredString.Impl.<Color>create(msgs.ok()));
		return result;
	}

}
