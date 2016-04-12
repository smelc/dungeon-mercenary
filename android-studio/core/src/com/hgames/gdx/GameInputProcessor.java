package com.hgames.gdx;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.Tags;

import squidpony.squidgrid.Direction;

/**
 * The main input processor: the one used when the game is running.
 * 
 * @author smelC
 */
public class GameInputProcessor implements InputProcessor {

	protected final GDXGame game;
	protected final GDXKeysInterpretation ki;

	/**
	 * @param game
	 *            The master game
	 * @param ki
	 *            How to interpret key events.
	 */
	public GameInputProcessor(GDXGame game, GDXKeysInterpretation ki) {
		this.game = game;
		this.ki = ki;
	}

	@Override
	public boolean keyDown(int keycode) {
		if (!game.isPlayerTurn() && !game.isLost()) {
			handleNotPlayerTurn(game);
			return false;
		}

		final Stage stage = game.getStage();
		if (stage != null) {
			final boolean handled = stage.keyDown(keycode);
			if (handled)
				return true;
		}

		return false;
	}

	@Override
	public boolean keyUp(int keycode) {
		final boolean lost = game.isLost();
		if (game.isPlayerTurn()) {
			if (lost)
				return false;
			else {
				final Stage stage = game.getStage();
				if (stage != null) {
					final boolean handled = stage.keyUp(keycode);
					if (handled)
						return true;
				}

				final Direction d = getArrowDirection(keycode);
				if (d == null)
					return false;
				else {
					handleDirection(d);
					return true;
				}
			}
		} else {
			if (!lost) {
				handleNotPlayerTurn(game);
				return false;
			}
		}

		return false;
	}

	@Override
	public boolean keyTyped(char character) {
		final boolean lost = game.isLost();

		if (!game.isPlayerTurn() && !lost) {
			handleNotPlayerTurn(game);
			return false;
		}

		final Stage stage = game.getStage();
		if (stage != null) {
			final boolean handled = stage.keyTyped(character);
			if (handled)
				return true;
		}

		final Direction d = ki.getDirection(character);
		if (!lost && d != null) {
			/* Move, disallowed when 'lost' */
			handleDirection(d);
			return true;
		}

		final Boolean offset = ki.isOffset(character);
		if (offset != null) {
			/* Resize, allowed when 'lost' */
			if (game.getSizeManager().acceptsCellSizeOffset(game, offset))
				game.handleCellSizeOffset(offset);
			return true;
		}

		if (ki.isToggleInventory(character)) {
			final IGameMenusManager mm = game.getMenusManager();
			if (mm.isInventoryOpen()) {
				/* Close it */
				mm.closeInventory();
				game.getRenderingNeeds().stage |= true;
				return true;
			} else {
				/* Allowed when 'lost' */
				mm.openInventory(game.getPlayers(false).get(0));
				return true;
			}
		}

		if (Global.DEBUG && ki.isOmniscienceToggle(character)) {
			/* Allowed when 'lost' */
			final Global global = game.getGlobal();
			global.omniscient = !global.omniscient;
			/* Redraw map */
			game.putMapsForPlayers(true);
			/* Request rendering */
			game.getRenderingNeeds().stage |= true;
			return true;
		}

		if (!lost && ki.isWaiting(character)) {
			/* Disallowed when 'lost' */
			game.rightAfterPlayerTurn(game.getPlayers(false).get(0));
			return true;
		}

		if (lost) {
			/*
			 * The user typed something unrecognized after loosing, going to the
			 * loose screen
			 */
			handleLoosing();
			return true;
		}

		final IGameMenusManager mm = game.getMenusManager();
		if (ki.isEscape(character)) {
			if (mm.isSomeMenuOpen()) {
				mm.closeAnyMenu();
				game.getRenderingNeeds().stage |= true;
			} else {
				mm.openResumeSaveQuitMenu(Direction.NONE);
			}
			return true;
		}

		// /* Unrecognized */
		/*
		 * No it's up to menu implementors to add the appropriate listener that
		 * does that
		 */
		// if (mm.isSomeMenuOpen()) {
		// if (mm.isSomeMenuOpen()) {
		// /* But a menu is open, close it */
		// mm.closeAnyMenu();
		// game.getRenderingNeeds().stage |= true;
		// return true;
		// }
		// }

		return false;
	}

	@Override
	public boolean touchDown(int screenX, int screenY, int pointer, int button) {
		final Stage stage = game.getStage();
		if (stage == null)
			return warnNullStage();
		else {
			final boolean lost = game.isLost();
			if (lost) {
				handleLoosing();
				return true;
			}
			return stage.touchDown(screenX, screenY, pointer, button);
		}
	}

	@Override
	public boolean touchUp(int screenX, int screenY, int pointer, int button) {
		final Stage stage = game.getStage();
		if (stage == null)
			return warnNullStage();
		else {
			/* No need to handle loosing, done in #touchDown */
			return stage.touchUp(screenX, screenY, pointer, button);
		}
	}

	@Override
	public boolean touchDragged(int screenX, int screenY, int pointer) {
		if (!game.isPlayerTurn() && !game.isLost()) {
			handleNotPlayerTurn(game);
			return false;
		}

		return false;
	}

	@Override
	public boolean mouseMoved(int screenX, int screenY) {
		final Stage stage = game.getStage();
		if (stage == null)
			return warnNullStage();
		else {
			/* Allowed when game was lost */
			return stage.mouseMoved(screenX, screenY);
		}
	}

	@Override
	public boolean scrolled(int amount) {
		if (!game.isPlayerTurn()) {
			handleNotPlayerTurn(game);
			return false;
		}

		if (game.isLost())
			/* Do nothing */
			return true;

		final boolean lost = game.getPlayers(true).isEmpty();
		if (lost)
			return handleLoosing();
		else
			game.getMenusManager().openResumeSaveQuitMenu(0 < amount ? Direction.DOWN : Direction.UP);
		return true;
	}

	private Direction getArrowDirection(int keycode) {
		switch (keycode) {
		case Input.Keys.NUMPAD_3:
			return Direction.DOWN_RIGHT;
		case Input.Keys.NUMPAD_2:
		case Input.Keys.DOWN:
			return Direction.DOWN;
		case Input.Keys.NUMPAD_1:
			return Direction.DOWN_LEFT;
		case Input.Keys.NUMPAD_4:
		case Input.Keys.LEFT:
			return Direction.LEFT;
		case Input.Keys.NUMPAD_7:
			return Direction.UP_LEFT;
		case Input.Keys.UP:
		case Input.Keys.NUMPAD_8:
			return Direction.UP;
		case Input.Keys.NUMPAD_9:
			return Direction.UP_RIGHT;
		case Input.Keys.NUMPAD_6:
		case Input.Keys.RIGHT:
			return Direction.RIGHT;
		default:
			return null;
		}
	}

	private void handleDirection(Direction d) {
		game.tryMove(game.getPlayerWhoseTurnIsNext(), d);
		assert game.isPlayerTurn();
	}

	/**
	 * @return Whether the command was handled
	 */
	private boolean handleLoosing() {
		game.handleLoosing();
		return true;
	}

	private boolean warnNullStage() {
		System.out.println("Unexpected state in " + getClass().getSimpleName());
		return false;
	}

	public static void handleNotPlayerTurn(Game<?> game) {
		Global.log(Tags.INPUT,
				"It isn't the player's turn when entering the input handler. This is a very serious bug, but I'll circumvent it. Please correct me.");
		game.getScheduler().playBeforePlayerTurn();
	}
}
