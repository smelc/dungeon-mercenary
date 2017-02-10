package com.hgames.gdx.dm.screen;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.Future;
import com.hgames.core.dm.highscores.HighScores;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.lib.collection.list.Lists;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class HighScoresLoadingScreen extends AbstractLoadingScreen<HighScores> {

	HighScoresLoadingScreen(AbstractScreen.ScreenInput<Color> si) {
		super(si, si.ipd.getAchievementsAndHighScoresCenter().getHighScores(null), INITIAL_TIMEOUT);
	}

	private HighScoresLoadingScreen(AbstractScreen.ScreenInput<Color> si, Future<HighScores> future,
			int timeout) {
		super(si, future, timeout);
	}

	@Override
	protected AbstractScreen<Color> clone(int newBound) {
		return new HighScoresLoadingScreen(toScreenInput(), future, newBound);
	}

	@Override
	protected AbstractScreen<Color> cannotLoadScreen() {
		return new CannotLoadHighScoresScreen(toScreenInput());
	}

	@Override
	protected AbstractScreen<Color> successScreen(HighScores data) {
		return new HighScoresScreen(toScreenInput(), data);
	}

	@Override
	protected List<IColoredString<Color>> buildButtonsText(IMessages msgs) {
		final IColoredString<Color> result = IColoredString.Impl
				.create(global.messages.waitingForHighScores(remainingWaitingTime));
		return Lists.newSingletonArrayList(result);
	}

}
