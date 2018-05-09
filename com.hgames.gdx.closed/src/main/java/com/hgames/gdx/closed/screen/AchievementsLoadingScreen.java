package com.hgames.gdx.closed.screen;

import java.util.EnumSet;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Future;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.messages.IMessages;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.level.ILevelIdentifier;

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
public class AchievementsLoadingScreen<I extends ILevelIdentifier>
		extends AbstractLoadingScreen<I, EnumSet<Achievement>> {

	protected AchievementsLoadingScreen(AbstractScreen.ScreenInput<I, Color> si) {
		this(si, INITIAL_TIMEOUT, si.ipd.getAchievementsAndHighScoresCenter().getAchievedAchievements());
	}

	private AchievementsLoadingScreen(AbstractScreen.ScreenInput<I, Color> si, int waitingTimeBound,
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
	protected AbstractScreen<I, Color> clone(int newBound) {
		return new AchievementsLoadingScreen<I>(toScreenInput(), newBound, future);
	}

	@Override
	protected AbstractScreen<I, Color> cannotLoadScreen() {
		return new CannotLoadAchievementsScreen<I>(toScreenInput());
	}

	@Override
	protected AbstractScreen<I, Color> successScreen(EnumSet<Achievement> data) {
		return new AchievementsScreen<I>(toScreenInput(), data);
	}

}