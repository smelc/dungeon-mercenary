package com.hgames.gdx.closed;

import com.badlogic.gdx.InputAdapter;
import com.hgames.gdx.closed.screen.AbstractScreen;

/**
 * Events that should always be interpreted, no matter the screen.
 * 
 * @author smelC
 */
public class AnywhereInputProcessor extends InputAdapter {

	protected final AbstractScreen<?, ?> screen;

	public AnywhereInputProcessor(AbstractScreen<?, ?> screen) {
		this.screen = screen;
	}

	@Override
	public boolean keyDown(int keycode) {
		if (screen.getKeys().isFullScreen(keycode)) {
			screen.toggleFullScreen();
			return true;
		} else
			return false;
	}

}
