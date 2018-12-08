package com.hgames.gdx.closed.screen;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.hgames.core.Future;
import com.hgames.core.Utils;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 * 
 * @see AchievementsScreen
 * 
 * @param <T>
 *            The type of data being loaded
 */
/*
 * A subtype of AbstractMenuScreen, because we display a single centered line.
 * It's easier to do it as a fake menu than being a subtype of TextScreen.
 */
public abstract class AbstractLoadingScreen<I extends ILevelIdentifier, T> extends AbstractMenuScreen<I> {

	private boolean goBackToStartup = false;
	private boolean goToCannotLoadScreen = false;

	protected final Future<T> future;

	private final int waitingTimeBound;
	protected int remainingWaitingTime;
	private float renderingTime;

	static final int INITIAL_TIMEOUT = 3;

	/**
	 * @param si
	 * @param future
	 * @param timeout
	 *            The timeout to use. Must be {@link #INITIAL_TIMEOUT} when
	 *            first creating the screen.
	 */
	protected AbstractLoadingScreen(AbstractScreen.ScreenInput<I, Color> si, Future<T> future, int timeout) {
		super(si);

		/* So that the remaining time is updated */
		Gdx.graphics.setContinuousRendering(true);

		this.waitingTimeBound = timeout;
		this.remainingWaitingTime = waitingTimeBound;

		this.future = future;
	}

	@Override
	public void render0(float delta) {
		renderingTime += delta;

		if (future.isSet()) {
			/* Data arrived! */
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
	protected void interceptShortcutsHelper(List<IColoredString<Color>> buttons, MenuShortcutsHelper helper) {
		helper.addDoNotBind(0);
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
	protected AbstractScreen<I, Color> getNext0() {
		if (goBackToStartup)
			return new StartupScreen<I>(toScreenInput());
		if (goToCannotLoadScreen)
			return cannotLoadScreen();
		if (future.isSet()) {
			return successScreen(future.get());
		}
		throw Utils.newImplementMeISE();
	}

	@Override
	protected AbstractScreen<I, Color> getNextAfterResize() {
		final int waited = waitingTimeBound - remainingWaitingTime;
		if (waited <= 0)
			return cannotLoadScreen();
		else
			return clone(waitingTimeBound - waited);
	}

	protected abstract AbstractScreen<I, Color> clone(int newBound);

	/**
	 * @return The screen to show if data cannot be loaded
	 */
	protected abstract AbstractScreen<I, Color> cannotLoadScreen();

	/**
	 * @param data
	 *            The data loaded.
	 * @return The screen to show after data was obtained.
	 */
	protected abstract AbstractScreen<I, Color> successScreen(T data);

}