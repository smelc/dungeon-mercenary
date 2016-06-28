package com.hgames.gdx.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;

/**
 * A menu screen that disposes itself after some time.
 * 
 * @author smelC
 */
public abstract class TimeoutedMenuScreen extends AbstractMenuScreen {

	/** The time to wait, in seconds. */
	protected final int timeout;

	/** The time the screen has been shown, in seconds */
	protected float renderingTime;

	TimeoutedMenuScreen(com.hgames.gdx.screen.AbstractScreen.ScreenInput<Color> si, int timeout) {
		super(si);
		if (timeout < 0)
			throw new IllegalStateException();
		this.timeout = timeout;
	}

	@Override
	public void render(float delta) {
		renderingTime += delta;
		if (timeout < renderingTime)
			dispose();
		else
			super.render(delta);
	}

	@Override
	protected void prePanelBuildHook() {
		super.prePanelBuildHook();

		if (menu == null)
			return;

		/* Kinda specific, but sounds like it'll apply to all subtypes */

		menu.bgColor = colorCenter.getBlack();
		menu.buttonMargin = 0;
		menu.buttonsMarginColor = null;
		menu.cornerStyle = null;

		menu.addDoNotBind(0);
	}

	protected int getRemainingTime() {
		return timeout - MathUtils.floor(renderingTime);
	}

}
