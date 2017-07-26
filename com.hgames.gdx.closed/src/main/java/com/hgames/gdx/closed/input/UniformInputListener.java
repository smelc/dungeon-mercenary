package com.hgames.gdx.closed.input;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;

/**
 * A listener that does the same action for all events.
 * 
 * @author smelC
 */
public abstract class UniformInputListener extends InputListener {

	@Override
	public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
		if (!event.isHandled()) {
			doIt();
			return true;
		} else
			return false;
	}

	@Override
	public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
		if (!event.isHandled())
			doIt();
	}

	@Override
	public void touchDragged(InputEvent event, float x, float y, int pointer) {
		if (!event.isHandled())
			doIt();
	}

	@Override
	public boolean mouseMoved(InputEvent event, float x, float y) {
		if (!event.isHandled()) {
			doIt();
			return true;
		} else
			return false;
	}

	@Override
	public boolean scrolled(InputEvent event, float x, float y, int amount) {
		if (!event.isHandled()) {
			doIt();
			return true;
		} else
			return false;
	}

	@Override
	public boolean keyDown(InputEvent event, int keycode) {
		if (!event.isHandled()) {
			doIt();
			return true;
		} else
			return false;
	}

	@Override
	public boolean keyUp(InputEvent event, int keycode) {
		if (!event.isHandled()) {
			doIt();
			return true;
		} else
			return false;
	}

	@Override
	public boolean keyTyped(InputEvent event, char character) {
		if (!event.isHandled()) {
			doIt();
			return true;
		} else
			return false;
	}

	protected abstract void doIt();

}
