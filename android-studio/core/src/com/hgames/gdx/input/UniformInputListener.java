package com.hgames.gdx.input;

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
		doIt();
		return true;
	}

	@Override
	public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
		doIt();
	}

	@Override
	public void touchDragged(InputEvent event, float x, float y, int pointer) {
		doIt();
	}

	@Override
	public boolean mouseMoved(InputEvent event, float x, float y) {
		doIt();
		return true;
	}

	@Override
	public boolean scrolled(InputEvent event, float x, float y, int amount) {
		doIt();
		return true;
	}

	@Override
	public boolean keyDown(InputEvent event, int keycode) {
		System.out.println("Receiving keyDown: " + keycode);
		doIt();
		return true;
	}

	@Override
	public boolean keyUp(InputEvent event, int keycode) {
		System.out.println("Receiving keyUp: " + keycode);
		doIt();
		return true;
	}

	@Override
	public boolean keyTyped(InputEvent event, char character) {
		System.out.println("Receiving keyTyped: " + character);
		doIt();
		return true;
	}

	protected abstract void doIt();

}
