package com.hgames.gdx.closed.widget;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public abstract class YesNoPanel extends TextAndChoicesPanel {

	protected static final int NO_INDEX = 0;
	protected static final int YES_INDEX = 1;

	public YesNoPanel(GDXGame<?> game, float width, List<? extends IColoredString<Color>> text) {
		super(game, width, text, buildButtons(game.getMessages()), YES_INDEX);
	}

	@Override
	protected void selectedButton(int idx) {
		switch (idx) {
		case NO_INDEX:
			no();
			return;
		case YES_INDEX:
			yes();
			return;
		default:
			Global.errLog(Tags.INPUT, "Unexpected button index in " + getClass().getSimpleName() + ": " + idx);
			return;
		}
	}

	protected abstract void no();

	protected abstract void yes();

	private static List<? extends IColoredString<Color>> buildButtons(IMessages msgs) {
		final List<IColoredString<Color>> result = new ArrayList<IColoredString<Color>>();

		assert result.size() == NO_INDEX;
		result.add(IColoredString.Impl.<Color>create(msgs.no()));
		assert result.size() == YES_INDEX;
		result.add(IColoredString.Impl.<Color>create(msgs.yes()));

		return result;
	}

}
