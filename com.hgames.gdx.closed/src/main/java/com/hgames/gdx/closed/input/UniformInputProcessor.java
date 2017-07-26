package com.hgames.gdx.closed.input;

import com.badlogic.gdx.InputProcessor;

/**
 * A processor that does the same action for all events.
 * 
 * @author smelC
 */
public abstract class UniformInputProcessor implements InputProcessor {

	@Override
	public boolean keyDown(int keycode) {
		return false;
	}

	@Override
	public boolean keyUp(int keycode) {
		return false;
	}

	@Override
	public boolean keyTyped(char character) {
		doIt();
		return true;
	}

	@Override
	public boolean touchDown(int screenX, int screenY, int pointer, int button) {
		doIt();
		return true;
	}

	@Override
	public boolean touchUp(int screenX, int screenY, int pointer, int button) {
		doIt();
		return true;
	}

	@Override
	public boolean touchDragged(int screenX, int screenY, int pointer) {
		doIt();
		return true;
	}

	@Override
	public boolean mouseMoved(int screenX, int screenY) {
		doIt();
		return true;
	}

	@Override
	public boolean scrolled(int amount) {
		doIt();
		return true;
	}

	protected abstract void doIt();
}
