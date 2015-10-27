package com.hgames.gdx;

import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.hgames.shared.Global;

import squidpony.squidgrid.Direction;

/**
 * @author Clément Hurlin
 */
public class GDXInputProcessor implements InputProcessor {

	protected final GDXGame game;
	protected final GDXKeysInterpretation ki;

	/**
	 * @param game
	 *            The master game
	 * @param ki
	 *            How to interpret key events.
	 */
	public GDXInputProcessor(GDXGame game, GDXKeysInterpretation ki) {
		this.game = game;
		this.ki = ki;
	}

	@Override
	public boolean keyDown(int keycode) {
		if (!game.isPlayerTurn()) {
			/* Ignore, but go on */
			game.playUntilPlayerTurn();
			return false;
		}

		return false;
	}

	@Override
	public boolean keyUp(int keycode) {
		if (!game.isPlayerTurn()) {
			/* Ignore, but go on */
			game.playUntilPlayerTurn();
			return false;
		}

		return false;
	}

	@Override
	public boolean keyTyped(char character) {
		if (!game.isPlayerTurn()) {
			/* Ignore, but go on */
			game.playUntilPlayerTurn();
			return false;
		}

		final Direction d = ki.getDirection(character);
		if (d != null) {
			game.tryMove(d);
			return true;
		}

		final Boolean offset = ki.isOffset(character);
		if (offset != null) {
			if (game.acceptsCellSizeOffset(offset))
				game.handleCellSizeOffset(offset);
			return true;
		}

		if (ki.isOpenInventory(character)) {
			game.openInventory();
			return true;
		}

		if (ki.isOmniscienceToggle(character)) {
			final Global global = game.getGlobal();
			global.omniscient = !global.omniscient;
			/* Redraw map */
			game.putMaps(true);
			/* Request rendering */
			game.getRenderingNeeds().global = true;
			return true;
		}

		if (ki.isWaiting(character)) {
			/* Easy */
			game.popPlayerTurn();
			return true;
		}

		/* Unrecognized */
		return false;
	}

	@Override
	public boolean touchDown(int screenX, int screenY, int pointer, int button) {
		final Stage stage = game.getStage();
		if (stage == null)
			return warnNullStage();
		else
			return stage.touchDown(screenX, screenY, pointer, button);
	}

	@Override
	public boolean touchUp(int screenX, int screenY, int pointer, int button) {
		final Stage stage = game.getStage();
		if (stage == null)
			return warnNullStage();
		else
			return stage.touchUp(screenX, screenY, pointer, button);
	}

	@Override
	public boolean touchDragged(int screenX, int screenY, int pointer) {
		if (!game.isPlayerTurn()) {
			/* Ignore, but go on */
			game.playUntilPlayerTurn();
			return false;
		}

		return false;
	}

	@Override
	public boolean mouseMoved(int screenX, int screenY) {
		if (!game.isPlayerTurn()) {
			/* Ignore, but go on */
			game.playUntilPlayerTurn();
			return false;
		}

		return false;
	}

	@Override
	public boolean scrolled(int amount) {
		if (!game.isPlayerTurn()) {
			/* Ignore, but go on */
			game.playUntilPlayerTurn();
			return false;
		}

		game.openResumeSaveQuitMenu(0 < amount ? Direction.DOWN : Direction.UP);
		return true;
	}

	private boolean warnNullStage() {
		System.out.println("Unexpected state in " + getClass().getSimpleName());
		return false;
	}

}
