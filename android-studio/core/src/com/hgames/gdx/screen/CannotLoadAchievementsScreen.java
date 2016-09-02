package com.hgames.gdx.screen;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.shared.Utils;
import com.hgames.shared.messages.IMessages;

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
		return Utils.newSingletonArrayList(ics);
	}

	@Override
	protected AbstractScreen<Color> cloneScreen() {
		return new CannotLoadAchievementsScreen(toScreenInput());
	}

}
