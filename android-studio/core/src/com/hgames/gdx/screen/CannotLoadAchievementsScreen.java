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
		super(si, 3);
	}

	@Override
	protected List<IColoredString<Color>> buildButtonsText(IMessages msgs) {
		final IColoredString<Color> ics = IColoredString.Impl
				.<Color> create(msgs.achievementsCannotBeLoaded());
		return Utils.newSingletonArrayList(ics);
	}

	@Override
	protected void cancel() {
		dispose();
	}

	@Override
	protected boolean showCancelInTip() {
		return false;
	}

	@Override
	protected void selectedButton(int i) {
	}

	@Override
	protected AbstractScreen<Color> getNext0() {
		return new StartupScreen(toScreenInput());
	}

	@Override
	protected AbstractScreen<Color> getNextAfterResize() {
		final int remainingTime = getRemainingTime();
		if (remainingTime <= 0)
			/* Shown long enough */
			return new StartupScreen(toScreenInput());
		else
			/* Still some time */
			return new CannotLoadAchievementsScreen(toScreenInput());
	}

}
