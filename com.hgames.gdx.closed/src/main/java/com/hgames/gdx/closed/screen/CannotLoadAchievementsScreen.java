package com.hgames.gdx.closed.screen;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.messages.IMessages;
import com.hgames.lib.collection.list.Lists;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class CannotLoadAchievementsScreen extends TimeoutedMenuScreen {

	CannotLoadAchievementsScreen(ScreenInput<Color> si) {
		super(si);
	}

	@Override
	protected List<IColoredString<Color>> buildButtonsText(IMessages msgs) {
		final IColoredString<Color> ics = IColoredString.Impl
				.<Color> create(msgs.achievementsCannotBeLoaded());
		return Lists.newSingletonArrayList(ics);
	}

	@Override
	protected AbstractScreen<Color> cloneScreen() {
		return new CannotLoadAchievementsScreen(toScreenInput());
	}

}
