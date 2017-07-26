package com.hgames.gdx.closed.screen;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.messages.IMessages;
import com.hgames.lib.collection.list.Lists;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class CannotLoadHighScoresScreen extends TimeoutedMenuScreen {

	CannotLoadHighScoresScreen(AbstractScreen.ScreenInput<Color> si) {
		super(si);
	}

	@Override
	protected AbstractScreen<Color> cloneScreen() {
		return new CannotLoadHighScoresScreen(toScreenInput());
	}

	@Override
	protected List<IColoredString<Color>> buildButtonsText(IMessages msgs) {
		final IColoredString<Color> ics = IColoredString.Impl.<Color> create(msgs.highScoresCannotBeLoaded());
		return Lists.newSingletonArrayList(ics);
	}

}
