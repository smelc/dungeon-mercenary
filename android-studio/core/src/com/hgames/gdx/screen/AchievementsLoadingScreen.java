package com.hgames.gdx.screen;

import java.util.EnumSet;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.hgames.shared.Future;
import com.hgames.shared.Utils;
import com.hgames.shared.achievements.Achievement;
import com.hgames.shared.messages.IMessages;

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
public class AchievementsLoadingScreen extends AbstractMenuScreen {

	private boolean goBackToStartup = false;
	private boolean goToCannotLoadScreen = false;

	protected final Future<EnumSet<Achievement>> future;

	protected final int waitingTimeBound;

	protected int remainingWaitingTime;

	protected float renderingTime;

	protected AchievementsLoadingScreen(AbstractScreen.ScreenInput<Color> si, int waitingTimeBound) {
		super(si);

		/* So that the remaining time is updated */
		Gdx.graphics.setContinuousRendering(true);

		this.waitingTimeBound = waitingTimeBound;
		this.remainingWaitingTime = waitingTimeBound;

		this.future = si.ipd.getAchievementsCenter().getAchievedAchievements();
	}

	@Override
	public void render(float delta) {
		renderingTime += delta;

		if (future.isSet()) {
			/* Achievements arrived! */
			dispose();
		} else {
			if (waitingTimeBound <= renderingTime) {
				/* Too long */
				goToCannotLoadScreen = true;
				dispose();
			} else {
				final int waited = waitingTimeBound - remainingWaitingTime;
				if (waited < MathUtils.floor(renderingTime)) {
					if (remainingWaitingTime == 0) {
						cancel();
						dispose();
					} else {
						remainingWaitingTime--;
						/* Change counter */
						menu = null;
						super.render(delta);
					}
					assert 0 <= remainingWaitingTime;
				} else
					super.render(delta);
			}
		}
	}

	@Override
	public void dispose() {
		/* Restore behavior changed at creation */
		if (!disposed)
			Gdx.graphics.setContinuousRendering(false);

		super.dispose();
		/* To go on */
		Gdx.graphics.requestRendering();
	}

	@Override
	protected List<IColoredString<Color>> buildButtonsText(IMessages msgs) {
		final IColoredString<Color> result = IColoredString.Impl
				.create(global.messages.waitingForAchievements(remainingWaitingTime));
		return Utils.newSingletonArrayList(result);
	}

	@Override
	protected void prePanelBuildHook() {
		super.prePanelBuildHook();

		if (menu == null)
			/* Weird */
			return;

		menu.bgColor = null;
		menu.buttonMargin = 0;
		menu.buttonsMarginColor = null;
		menu.cornerStyle = null;
		menu.addDoNotBind(0);
	}

	@Override
	protected void cancel() {
		goBackToStartup = true;
	}

	@Override
	protected boolean showCancelInTip() {
		return false;
	}

	@Override
	protected void selectedButton(int i) {
		/* Nothing to do */
	}

	@Override
	protected AbstractScreen<Color> getNext0() {
		if (goBackToStartup)
			return new StartupScreen(toScreenInput());
		if (goToCannotLoadScreen)
			return new CannotLoadAchievementsScreen(toScreenInput());
		if (future.isSet()) {
			return new AchievementsScreen(toScreenInput(), future.get());
		}
		throw Utils.newImplementMeISE();
	}

	@Override
	protected AbstractScreen<Color> getNextAfterResize() {
		final int waited = waitingTimeBound - remainingWaitingTime;
		if (waited <= 0)
			return new CannotLoadAchievementsScreen(toScreenInput());
		else
			return new AchievementsLoadingScreen(toScreenInput(), waitingTimeBound - waited);
	}

}