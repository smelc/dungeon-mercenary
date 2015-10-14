package com.hgames.gdx;

import squidpony.squidgrid.Direction;

import com.badlogic.gdx.InputProcessor;

/**
 * @author Clément Hurlin
 */
public class GDXInputProcessor implements InputProcessor {

	protected final GDXGame gdxGame;
	protected final GDXKeysInterpretation ki;

	public GDXInputProcessor(GDXGame gdxGame, GDXKeysInterpretation ki) {
		this.gdxGame = gdxGame;
		this.ki = ki;
	}

	@Override
	public boolean keyDown(int keycode) {
		if (!gdxGame.isPlayerTurn()) {
			/* Ignore, but go on */
			gdxGame.playUntilPlayerTurn();
			return false;
		}

		return false;
	}

	@Override
	public boolean keyUp(int keycode) {
		if (!gdxGame.isPlayerTurn()) {
			/* Ignore, but go on */
			gdxGame.playUntilPlayerTurn();
			return false;
		}

		return false;
	}

	@Override
	public boolean keyTyped(char character) {
		if (!gdxGame.isPlayerTurn()) {
			/* Ignore, but go on */
			gdxGame.playUntilPlayerTurn();
			return false;
		}

		final Direction d = ki.getDirection(character);
		if (d != null) {
			gdxGame.tryMove(d);
			return true;
		}

		final Boolean offset = ki.isOffset(character);
		if (offset != null) {
			if (gdxGame.acceptsCellSizeOffset(offset))
				gdxGame.handleCellSizeOffset(offset);
			return true;
		}

		if (ki.isInventory(character)) {
			gdxGame.openInventory();
			return true;
		}

		/* Unrecognized */
		return false;
	}

	@Override
	public boolean touchDown(int screenX, int screenY, int pointer, int button) {
		if (!gdxGame.isPlayerTurn()) {
			/* Ignore, but go on */
			gdxGame.playUntilPlayerTurn();
			return false;
		}

		return false;
	}

	@Override
	public boolean touchUp(int screenX, int screenY, int pointer, int button) {
		if (!gdxGame.isPlayerTurn()) {
			/* Ignore, but go on */
			gdxGame.playUntilPlayerTurn();
			return false;
		}

		return false;
	}

	@Override
	public boolean touchDragged(int screenX, int screenY, int pointer) {
		if (!gdxGame.isPlayerTurn()) {
			/* Ignore, but go on */
			gdxGame.playUntilPlayerTurn();
			return false;
		}

		return false;
	}

	@Override
	public boolean mouseMoved(int screenX, int screenY) {
		if (!gdxGame.isPlayerTurn()) {
			/* Ignore, but go on */
			gdxGame.playUntilPlayerTurn();
			return false;
		}

		return false;
	}

	@Override
	public boolean scrolled(int amount) {
		if (!gdxGame.isPlayerTurn()) {
			/* Ignore, but go on */
			gdxGame.playUntilPlayerTurn();
			return false;
		}

		return false;
	}

}
