package com.hgames.gdx.closed.screen;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Future;
import com.hgames.core.highscores.HighScores;
import com.hgames.core.messages.IMessages;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class HighScoresLoadingScreen<I extends ILevelIdentifier> extends AbstractLoadingScreen<I, HighScores> {

	HighScoresLoadingScreen(AbstractScreen.ScreenInput<I, Color> si) {
		super(si, si.ipd.getAchievementsAndHighScoresCenter().getHighScores(null), INITIAL_TIMEOUT);
	}

	private HighScoresLoadingScreen(AbstractScreen.ScreenInput<I, Color> si, Future<HighScores> future,
			int timeout) {
		super(si, future, timeout);
	}

	@Override
	protected AbstractScreen<I, Color> clone(int newBound) {
		return new HighScoresLoadingScreen<I>(toScreenInput(), future, newBound);
	}

	@Override
	protected AbstractScreen<I, Color> cannotLoadScreen() {
		return new CannotLoadHighScoresScreen<I>(toScreenInput());
	}

	@Override
	protected AbstractScreen<I, Color> successScreen(HighScores data) {
		return new HighScoresScreen<I>(toScreenInput(), data);
	}

	@Override
	protected List<IColoredString<Color>> buildButtonsText(IMessages msgs) {
		final IColoredString<Color> result = IColoredString.Impl
				.create(global.messages.waitingForHighScores(remainingWaitingTime));
		return Lists.newSingletonArrayList(result);
	}

}
