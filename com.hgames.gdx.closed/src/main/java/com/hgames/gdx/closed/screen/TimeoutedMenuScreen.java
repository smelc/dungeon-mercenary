package com.hgames.gdx.closed.screen;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * A menu screen that disposes itself after some time.
 * 
 * @author smelC
 */
public abstract class TimeoutedMenuScreen<I extends ILevelIdentifier> extends AbstractMenuScreen<I> {

	/** The time to wait, in seconds. */
	protected final int timeout;

	/** The time the screen has been shown, in seconds */
	protected float renderingTime;

	TimeoutedMenuScreen(com.hgames.gdx.closed.screen.AbstractScreen.ScreenInput<I, Color> si) {
		super(si);
		/* The default */
		this.timeout = AbstractLoadingScreen.INITIAL_TIMEOUT;
	}

	@Override
	public void render0(float delta) {
		renderingTime += delta;
		if (timeout < renderingTime)
			dispose();
		else
			super.render(delta);
	}

	@Override
	protected void interceptShortcutsHelper(List<IColoredString<Color>> buttons, MenuShortcutsHelper helper) {
		menu.getShortcutsHelper().addDoNotBind(0);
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

	protected int getRemainingTime() {
		return timeout - MathUtils.floor(renderingTime);
	}

	@Override
	protected AbstractScreen<I, Color> getNext0() {
		return new StartupScreen<I>(toScreenInput());
	}

	@Override
	protected AbstractScreen<I, Color> getNextAfterResize() {
		final int remainingTime = getRemainingTime();
		if (remainingTime <= 0)
			/* Shown long enough */
			return new StartupScreen<I>(toScreenInput());
		else
			/* Still some time */
			return cloneScreen();
	}

	/** Cannot be named {@code clone()} for GWT */
	protected abstract AbstractScreen<I, Color> cloneScreen();

}
