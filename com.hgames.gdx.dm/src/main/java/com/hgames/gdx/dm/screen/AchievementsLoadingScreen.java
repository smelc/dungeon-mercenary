package com.hgames.gdx.dm.screen;

import java.util.EnumSet;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.Future;
import com.hgames.core.dm.achievements.Achievement;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.lib.collection.list.Lists;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 * 
 * @see AchievementsScreen
 */
/*
 * A subtype of AbstractMenuScreen, because we display a single centered line.
 * It's easier to do it as a fake menu than being a subtype of TextScreen.
 */
public class AchievementsLoadingScreen extends AbstractLoadingScreen<EnumSet<Achievement>> {

	protected AchievementsLoadingScreen(AbstractScreen.ScreenInput<Color> si) {
		this(si, INITIAL_TIMEOUT, si.ipd.getAchievementsAndHighScoresCenter().getAchievedAchievements());
	}

	private AchievementsLoadingScreen(AbstractScreen.ScreenInput<Color> si, int waitingTimeBound,
			Future<EnumSet<Achievement>> future) {
		super(si, future, waitingTimeBound);
	}

	@Override
	protected List<IColoredString<Color>> buildButtonsText(IMessages msgs) {
		final IColoredString<Color> result = IColoredString.Impl
				.create(global.messages.waitingForAchievements(remainingWaitingTime));
		return Lists.newSingletonArrayList(result);
	}

	@Override
	protected AbstractScreen<Color> clone(int newBound) {
		return new AchievementsLoadingScreen(toScreenInput(), newBound, future);
	}

	@Override
	protected AbstractScreen<Color> cannotLoadScreen() {
		return new CannotLoadAchievementsScreen(toScreenInput());
	}

	@Override
	protected AbstractScreen<Color> successScreen(EnumSet<Achievement> data) {
		return new AchievementsScreen(toScreenInput(), data);
	}

}