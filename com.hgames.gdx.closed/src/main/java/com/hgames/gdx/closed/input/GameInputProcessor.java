package com.hgames.gdx.closed.input;

import java.util.List;
import java.util.Queue;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.utils.UIUtils;
import com.hgames.core.CurrentlyMoving;
import com.hgames.core.Global;
import com.hgames.core.PathChoosingMode;
import com.hgames.core.PathChoosingSolver;
import com.hgames.core.Utils;
import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.command.Command;
import com.hgames.core.effect.Effect;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.game.Game;
import com.hgames.core.game.GameExtras;
import com.hgames.core.game.IGame;
import com.hgames.core.game.InputService;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.input.IKeysInterpretation;
import com.hgames.core.input.IKeysInterpretation.Action;
import com.hgames.core.item.DistanceItem;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.messages.IMessages;
import com.hgames.core.move.MoveOption;
import com.hgames.core.panel.InventoryPanel;
import com.hgames.core.player.IWinOrLose;
import com.hgames.core.player.PlayerState;
import com.hgames.core.scheduling.Scheduler;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.actor.RosaceNButtons;
import com.hgames.gdx.closed.menus.GameMenusManager;
import com.hgames.gdx.closed.panel.DescriptionSolver;
import com.hgames.gdx.closed.panel.item.SpellCastingSolver;
import com.hgames.gdx.closed.widget.YesNoPanel;
import com.hgames.lib.Arrays;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.pair.Pair;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.game.IPlayerService;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Bresenham;
import squidpony.squidmath.Coord;

/**
 * The main input processor: the one used when the game is running.
 * 
 * @author smelC
 */
public class GameInputProcessor<I extends ILevelIdentifier> implements InputProcessor {

	protected final GDXGame<I> game;
	protected final IKeysInterpretation ki;
	private final CurrentlyMoving currentlyMoving;

	private static final Boolean ALLOW_COMMAND_MODE = Boolean.FALSE;

	public static final Boolean INPUT_DEBUG = Boolean.FALSE;

	/**
	 * @param game
	 *            The master game
	 * @param ki
	 *            How to interpret key events.
	 */
	public GameInputProcessor(GDXGame<I> game, IKeysInterpretation ki) {
		this.game = game;
		this.ki = ki;
		this.currentlyMoving = new CurrentlyMoving();
	}

	@Override
	public boolean keyDown(int keycode) {
		if (isLocked())
			return false;

		final boolean isPlayerTurn = game.getPlayerService().isPlayerTurn();
		final boolean lost = game.getExtras().isLost();
		final boolean someCapturingMenu = game.getMenusManager().isSomeCapturingMenuOpen();

		if (!lost) {
			if (!isPlayerTurn) {
				handleNotPlayerTurn(game);
				return false;
			}

			assert isPlayerTurn;
			final Direction dir = getArrowDirection(keycode);
			/* If someCapturingMenu holds, we want the Stage to handle the arrow */
			if (dir != null && !someCapturingMenu) {
				if (INPUT_DEBUG.booleanValue())
					Global.infoLog(Tags.INPUT, "GIP::keyDown 1, marking player(s) as moving to: " + dir);
				currentlyMoving.setMoving(dir);
				if (handleDirection(dir, true))
					return true;
			}
		}

		final Stage stage = getStage();
		if (stage != null) {
			final boolean handled = stage.keyDown(keycode);
			if (handled)
				return true;
		}

		return false;
	}

	@Override
	public boolean keyUp(int keycode) {
		if (isLocked())
			return false;

		currentlyMoving.setNotMoving();

		final boolean lost = game.getExtras().isLost();
		final IPlayerService<IAnimate> ps = game.getPlayerService();
		if (ps.isPlayerTurn()) {
			if (lost)
				return false;

			final boolean someCapturingMenu = game.getMenusManager().isSomeCapturingMenuOpen();

			final Stage stage = getStage();
			if (stage != null) {
				final boolean handled = stage.keyUp(keycode);
				if (handled)
					return true;
			}

			if (tryExitCommandMode(keycode))
				return true;

			if (!someCapturingMenu) {
				if (handleSpellShortcut(keycode))
					return true;

				final PathChoosingMode tw = game.getThrowMode();

				if (tw != null && Keys.ENTER == keycode)
					return resolvePathChoosingMode(game);
			}

			return false;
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
		if (isLocked())
			return false;

		final GameExtras<?> gextras = game.getExtras();
		final boolean lost = gextras.isLost();

		if (!game.getPlayerService().isPlayerTurn() && !lost) {
			handleNotPlayerTurn(game);
			return false;
		}

		final Stage stage = getStage();
		if (stage != null) {
			final boolean handled = stage.keyTyped(character);
			if (handled)
				return true;
		}

		if (tryEnterCommandMode(character))
			return true;
		if (tryContinueOrCancelCommand(character))
			return true;

		final GameMenusManager<?> mm = game.getMenusManager();
		final boolean someCapturingMenu = mm.isSomeCapturingMenuOpen();

		final Direction d = ki.getDirection(character);
		if (!someCapturingMenu && !lost && d != null) {
			/* Move, disallowed when 'lost' */
			if (handleDirection(d, true))
				return true;
		}
		if (!someCapturingMenu && !lost && handleAlternativeKeyTypedDirection(character))
			return true;

		final Boolean offset = ki.isOffset(character);
		if (offset != null) {
			/* Resize, allowed when 'lost' */
			final boolean boffset = offset.booleanValue();
			if (game.getSizeManager().acceptsCellSizeOffset(game, boffset))
				game.handleCellSizeOffset(boffset);
			return true;
		}

		final boolean throwMode = gextras.isInPathChoosingMode();

		if (!throwMode) {
			for (ToggableMenu tp : ToggableMenu.values()) {
				switch (tp) {
				case CAST:
				case DROP:
				case QUAFF:
				case THROW: {
					final boolean done = toggleMenu(tp, character, lost, true);
					if (done)
						return true;
					continue;
				}
				case INVENTORY:
					final boolean done = toggleMenu(tp, character, lost, false);
					if (done)
						return true;
					continue;
				}
				throw Utils.newUnmatchedISE(tp);
			}
		}

		if (ki.isExplore(character) && !someCapturingMenu) {
			/* Toggle throw mode */
			final PathChoosingSolver pcs = throwMode ? null
					: new DescriptionSolver(game, game.getPlayerService().getPlayers(false).get(0));
			game.togglePathChoosingMode(pcs);
			return true;
		}

		if (ki.isHelp(character) && (!someCapturingMenu || mm.isHelpMenuOpen())) {
			if (mm.isHelpMenuOpen()) {
				/*
				 * This code isn't used, because GameInputProcessor is chainted when this panel
				 * is shown. But neverthless leaving it, in case.
				 */
				assert false;
				/* Close it */
				mm.closeHelpTextPanel();
				return true;
			} else {
				mm.openHelpTextPanel();
				return true;
			}
		}

		if (Global.DEBUG && !someCapturingMenu && ki.getAction(character) == Action.TOGGLE_OMNISCIENCE) {
			/* Allowed when 'lost' */
			Global.OMNISCIENT = !Global.OMNISCIENT;
			/* Redraw map */
			game.putMapsForPlayersOnScreen();
			game.requestRendering();
			return true;
		}

		if (!lost && !someCapturingMenu && ki.getAction(character) == Action.WAIT) {
			if (INPUT_DEBUG.booleanValue())
				Global.infoLog(Tags.INPUT, "GIP::keyTyped handling Action.WAIT");
			/* Disallowed when 'lost' */
			playerWait();
			return true;
		}

		if (lost) {
			/*
			 * The user typed something unrecognized after loosing, going to the loose
			 * screen
			 */
			handleLoosing();
			return true;
		}

		final boolean escape = ki.isEscape(character);
		final boolean backspace = ki.isBackSpace(character);
		if (escape || backspace) {
			if (mm.isSomeMenuOpen()) {
				// We wanna close the menu even if it doesn't capture input,
				// hence the call to isSomeMenuOpen instead
				// isSomeCapturingMenuOpen
				mm.closeAnyMenu();
				game.requestRendering();
			} else if (gextras.isInPathChoosingMode()) {
				gextras.turnPathChoosingModeOFF();
			} else if (escape && gextras.isInCommandMode()) {
				gextras.exitCommandMode(false);
			} else {
				mm.openResumeSaveQuitMenu();
			}
			return true;
		}

		// /* Unrecognized */

		return false;
	}

	private void playerWait() {
		final IAnimate player = game.getPlayerService().getFirstPlayer(true);
		game.getMessageService().write(game.getMessages().youWait(player));
		game.getSolveService().detectTraps(player);
		game.rightAfterPlayerTurn(player);
	}

	private boolean handleAlternativeKeyTypedDirection(char character) {
		Direction d = null;
		switch (character) {
		case '':
			/* Ctrl-l */
			d = Direction.RIGHT;
			break;
		case '':
			/* Ctrl-k */
			d = Direction.UP;
			break;
		case '':
			/* Ctrl-b */
			d = Direction.DOWN_LEFT;
			break;
		case '':
			/* Ctrl-n */
			d = Direction.DOWN_RIGHT;
			break;
		case '':
			/* Ctrl-u */
			d = Direction.UP_RIGHT;
			break;
		case '':
			/* Ctrl-y */
			d = Direction.UP_LEFT;
			break;
		default:
			/*
			 * Because for those two, no unicode char is generated for "ctrl+the character"
			 */
			if (Gdx.input.isKeyPressed(Keys.J))
				d = Direction.DOWN;
			else if (Gdx.input.isKeyPressed(Keys.H))
				d = Direction.LEFT;
			break;
		}
		if (d == null)
			return false;
		else {
			final boolean result = handleDirection(d, true);
			if (result && INPUT_DEBUG.booleanValue())
				Global.infoLog(Tags.INPUT, "GIP::handleAlternativeKeyTypedDirection success");
			return result;
		}
	}

	private boolean tryEnterCommandMode(char typed) {
		if (!ALLOW_COMMAND_MODE.booleanValue())
			return false;
		final GameExtras<?> gextras = game.getExtras();
		if (gextras.isInCommandMode())
			return false;
		if (!ki.isCommand(typed))
			return false;
		gextras.enterCommandMode();
		return true;
	}

	private boolean tryContinueOrCancelCommand(char typed) {
		if (!ALLOW_COMMAND_MODE.booleanValue())
			return false;
		final GameExtras<?> gextras = game.getExtras();
		if (!gextras.isInCommandMode())
			return false;
		if (ki.isBackSpace(typed)) {
			gextras.handleCommandBackspace();
			final Command command = gextras.getCommand();
			if (command == null || command.getText().isEmpty())
				gextras.exitCommandMode(false);
			return true;
		} else if (Character.isLetterOrDigit(typed) || typed == '+' || typed == ' ') {
			gextras.handleCommandCharacter(typed);
			return true;
		} else
			return false;
	}

	private boolean tryExitCommandMode(int keycode) {
		if (!ALLOW_COMMAND_MODE.booleanValue())
			return false;
		final GameExtras<?> gextras = game.getExtras();
		if (!gextras.isInCommandMode())
			return false;
		if (keycode == Keys.ESCAPE) {
			gextras.exitCommandMode(false);
			return true;
		}
		if (keycode == Keys.ENTER) {
			gextras.exitCommandMode(true);
			return true;
		}
		return false;
	}

	private boolean toggleMenu(ToggableMenu tp, char character, boolean lost, boolean openOnlyWhenNotLost) {
		final GameMenusManager<?> mm = game.getMenusManager();
		final boolean someMenu = mm.isSomeMenuOpen();
		if (Arrays.contains(ki.getShortcuts(tp.toAction()), character) && (!someMenu || mm.isToggableMenuOpen(tp))) {
			if (mm.isToggableMenuOpen(tp)) {
				/* Close it */
				mm.closeToggableMenu(tp);
				game.requestRendering();
				return true;
			} else {
				if (!openOnlyWhenNotLost || !lost) {
					mm.openToggableMenu(tp, game.getPlayerService().getPlayers(false).get(0));
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public boolean touchDown(int screenX, int screenY, int pointer, int button) {
		if (isLocked())
			return false;

		final Stage stage = getStage();
		if (stage == null)
			return false;
		else {
			final boolean lost = game.getExtras().isLost();
			if (lost) {
				handleLoosing();
				return true;
			}
			return stage.touchDown(screenX, screenY, pointer, button);
		}
	}

	@Override
	public boolean touchUp(int screenX, int screenY, int pointer, int button) {
		if (isLocked())
			return false;

		final Stage stage = game.getStage();
		if (stage == null)
			return false;
		else
			/* No need to handle loosing, done in #touchDown */
			return stage.touchUp(screenX, screenY, pointer, button);
	}

	@Override
	public boolean touchDragged(int screenX, int screenY, int pointer) {
		if (isLocked())
			return false;

		if (!game.getPlayerService().isPlayerTurn() && !game.getExtras().isLost()) {
			handleNotPlayerTurn(game);
			return false;
		}

		return false;
	}

	@Override
	public boolean mouseMoved(int screenX, int screenY) {
		if (isLocked())
			return false;

		final Stage stage = getStage();
		if (stage == null)
			return false;
		else
			/* Allowed when game was lost */
			return stage.mouseMoved(screenX, screenY);
	}

	@Override
	public boolean scrolled(int amount) {
		if (isLocked())
			return false;

		if (!game.getPlayerService().isPlayerTurn()) {
			handleNotPlayerTurn(game);
			return false;
		}

		final boolean lost = game.getExtras().isLost();

		if (lost) {
			/* Do nothing */
			return true;
		}

		final Stage stage = getStage();
		if (stage != null) {
			final boolean handled = stage.scrolled(amount);
			if (handled)
				return true;
		}

		game.getMenusManager().openResumeSaveQuitMenu();
		return true;
	}

	public CurrentlyMoving getCurrentlyMoving() {
		return currentlyMoving;
	}

	public boolean handleContinuousMove(float delta) {
		if (currentlyMoving.isEmpty())
			return false;
		currentlyMoving.addDeltaTime(delta);
		if (!currentlyMoving.shouldHandleContinuousMove())
			return false;
		if (game.getExtras().isLost()) {
			currentlyMoving.setNotMoving();
			return false;
		}
		final Direction dir = currentlyMoving.getMovingDirection();
		if (dir == null) {
			assert false;
			return false;
		}
		final boolean handled = handleDirection(dir, true);
		if (!handled)
			return false;
		if (INPUT_DEBUG.booleanValue())
			Global.infoLog(Tags.INPUT, "GIP::handleContinuousMove");
		currentlyMoving.resetDelta();
		return true;
	}

	private /* @Nullable */ Stage getStage() {
		final Stage stage = game.getStage();
		if (stage == null)
			warnNullStage();
		return stage;
	}

	private boolean handleSpellShortcut(int keycode) {
		final int nb = getNumericValueOfFfoo(keycode);
		if (nb < 1)
			return false;
		final InventoryPanel pip = game.getInventoryPanel();
		return pip == null ? false : handleSpellSelection(game, pip.getSpellBoundBy(nb));
	}

	/**
	 * @param hlRosace Whether to ping the rosace
	 * @return Whether the direction was handled
	 */
	public boolean handleDirection(Direction d, boolean hlRosace) {
		final boolean result = handleDirection(d);
		if (hlRosace) {
			final RosaceNButtons rosace = game.rosaceNButtons;
			if (rosace != null && rosace.rosace != null)
				rosace.rosace.pressed(d, true);
		}
		return result;
	}

	/** @kreturn Whether the direction was handled */
	private boolean handleDirection(Direction d) {
		if (d == Direction.NONE) {
			if (INPUT_DEBUG.booleanValue())
				Global.infoLog(Tags.INPUT, "GIP::handleDirection 1/2 (wait)");
			playerWait();
			return true;
		}

		final GameExtras<?> gextras = game.getExtras();
		assert !gextras.isLost();

		if (gextras.isInPathChoosingMode()) {
			final PathChoosingMode throwMode = game.getThrowMode();
			assert throwMode != null;
			if (throwMode.userCursor == null) {
				Global.errLog(Tags.INPUT,
						"Cannot handle direction: " + d + ", because throwMode.orangePathEnd is null.");
				/* Cannot do */
				return false;
			}
			final Coord newEnd = throwMode.userCursor.translate(d);
			{
				final Coord vp = gextras.absoluteToSquidMapViewPort(newEnd);
				if (!DungeonUtility.inLevel(game.getCurrentLevel().grid.map, vp))
					/* Disallowed move */
					return false;
			}
			final IAnimate thrower = game.getPlayerService().getPlayerWhoseTurnItIs();
			final Queue<Coord> line = Bresenham.line2D(thrower.toCoord(), newEnd);
			throwMode.set(game, thrower, line);
			game.putMapsForPlayersOnScreen();
			game.requestRendering();
			return true;
		} else {
			final IAnimate player = game.getPlayerService().getPlayerWhoseTurnItIs();
			if (INPUT_DEBUG.booleanValue())
				Global.infoLog(Tags.INPUT, "GIP::handleDirection 2/2 (non wait)");
			game.tryMove(player, d, getMoveOption(game, player), false);
			return true;
		}
	}

	/**
	 * @return Whether the command was handled
	 */
	private boolean handleLoosing() {
		final List<IAnimate> players = game.getPlayerService().getPlayers(false);
		final IAttacker killer;
		if (players.isEmpty()) {
			Global.log(Tags.GAME, "Unexpected state: no player", true);
			killer = null;
		} else {
			final IAnimate player = players.get(0);
			final PlayerState pst = game.getPlayerService().getPlayerState(player);
			killer = pst == null ? null : pst.getKiller();
		}
		game.handleWinOrLose(new IWinOrLose.Lost(killer, game.getExtras().getScore()));
		return true;
	}

	private void warnNullStage() {
		Global.log(Tags.INPUT, "Unexpected state in " + getClass().getSimpleName() + ". There's no Stage.", true);
	}

	private boolean isLocked() {
		if (game.getInputService().isInputIgnored()) {
			if (Global.DEBUG)
				Global.infoLog(Tags.INPUT, "Ignoring input while game is locked");
			return true;
		} else
			return false;
	}

	/** Note that this method applies both for the numpad and for arrows. */
	public static /* @Nullable */ Direction getArrowDirection(int keycode) {
		switch (keycode) {
		/* Simulates NUMPAD_3, which is never received */
		case Input.Keys.PAGE_DOWN:
		case Input.Keys.NUMPAD_3: /* Numpad */
			return Direction.DOWN_RIGHT;
		case Input.Keys.NUMPAD_2:
		case Input.Keys.DOWN: /* Arrow */
			return Direction.DOWN;
		case Input.Keys.END: /* Simulates NUMPAD_1 ... */
		case Input.Keys.NUMPAD_1:
			return Direction.DOWN_LEFT;
		case Input.Keys.NUMPAD_4: /* Numpad.. */
		case Input.Keys.LEFT: /* Arrow... */
			return Direction.LEFT;
		case Input.Keys.NUMPAD_5:
			return Direction.NONE;
		case Input.Keys.HOME: /* Simulates... *//* Correct on FR/EN */
		case Input.Keys.NUMPAD_7:
			return Direction.UP_LEFT;
		case Input.Keys.UP:
		case Input.Keys.NUMPAD_8:
			return Direction.UP;
		case Input.Keys.PAGE_UP: /* Simulates... */
		case Input.Keys.NUMPAD_9:
			return Direction.UP_RIGHT;
		case Input.Keys.NUMPAD_6:
		case Input.Keys.RIGHT:
			return Direction.RIGHT;
		default:
			return null;
		}
	}

	public static /* @Nullable */ MoveOption getMoveOption(IGame<?, ?> game, IAnimate animate) {
		final boolean dash = Gdx.input.isKeyPressed(Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Keys.SHIFT_RIGHT);
		final boolean pull = Gdx.input.isKeyPressed(Keys.CONTROL_LEFT) || Gdx.input.isKeyPressed(Keys.CONTROL_RIGHT)
				|| (UIUtils.isMac && Gdx.input.isKeyPressed(Keys.SYM));
		final boolean leftSpecial = getSpecial(game, animate, true);
		final boolean rightSpecial = getSpecial(game, animate, false);
		return MoveOption.of(dash, leftSpecial, rightSpecial, pull);
	}

	private static boolean getSpecial(IGame<?, ?> game, IAnimate animate, boolean leftOrRight) {
		boolean result = Gdx.input.isKeyPressed(leftOrRight ? Keys.ALT_LEFT : Keys.ALT_RIGHT);
		final Attributes attrs = animate.getAttributes();
		if (result && attrs != null) {
			final Effect effect = attrs.getTemporaryEffect(EffectKind.SPECIAL_ATTACK_COOLDOWN);
			if (effect != null) {
				final List<Pair<Integer, Integer>> inProgress = effect.getInProgress();
				if (inProgress != null && !inProgress.isEmpty()) {
					final int sz = inProgress.size();
					int max = 0;
					for (int i = 0; i < sz; i++)
						max = Math.max(inProgress.get(i).fst.intValue(), max);
					if (0 < max) {
						result = false;
						if (animate.isPlayer())
							game.getMessageService().write(game.getMessages().youCannotUseASpecialAttackYet(max));
					}
				}
			}
		}
		return result;
	}

	/**
	 * @param game
	 * @return The player whose turn it is next now, if any.
	 */
	public static /* @Nullable */ IAnimate handleNotPlayerTurn(Game<?, ?> game) {
		final InputService is = game.getInputService();
		if (is.isIgnoringScheduling()) {
			if (game.isActing())
				return null;
			else {
				Global.errLog(Tags.SCHEDULING,
						"Game is ignoring scheduling, but no animations are running. This could lock the game. Fixing that. This is a very very serious bug. Please report me.");
				is.considerScheduling();
			}
		}
		final Scheduler scheduler = game.getScheduler();
		scheduler.playBeforePlayerTurn(is);
		return scheduler.isPlayerTurnNext() ? scheduler.getPlayerWhoseTurnIsNext() : null;
	}

	/**
	 * @param spell
	 *            The spell to switch to.
	 * @return Whether it was handled
	 */
	public static <I extends ILevelIdentifier> boolean handleSpellSelection(GDXGame<I> game,
			/* @Nullable */ Spell spell) {
		if (spell == null || spell.isBlank())
			return false;

		final boolean inThrowMode = game.getExtras().isInPathChoosingMode();
		/* @Nullable */ Spell spellInThrowMode = null;

		if (inThrowMode) {
			final PathChoosingMode pcMode = game.getThrowMode();
			final PathChoosingSolver solver = pcMode.getSolver();
			switch (solver.getPathChoosingSolverKind()) {
			case BOMB_THROWER:
			case DESCRIPTION:
			case POTION_THROWER:
				break;
			case SPELL_CASTING:
				final SpellCastingSolver<?, ?> scSolver = (SpellCastingSolver<?, ?>) solver;
				spellInThrowMode = scSolver.getSource();
				break;
			}
		}

		if (!spell.isReady()) {
			if (!inThrowMode) {
				final IMessageService ms = game.getMessageService();
				final IMessages msgs = game.getMessages();
				ms.write(msgs.youCannotCastThisSpellYet(spell.getSpellKind(), spell.getActualCooldown()));
			}
			/*
			 * else the info panel isn't there (there's the "cancel throw" button instead)
			 */
			return true;
		}

		if (inThrowMode)
			/* Turn the existing mode OFF */
			game.togglePathChoosingMode(null);

		if (spellInThrowMode == spell)
			/* The mode was turned OFF. It was a toggling action */
			return true;

		final IPlayerService<IAnimate> ps = game.getPlayerService();
		IAnimate player = ps.getPlayerWhoseTurnItIs();
		if (player == null) {
			/* Not the player's turn. */
			/* Try to make it happen nevertheless */
			player = handleNotPlayerTurn(game);
			if (player == null)
				/* There's nothing I can do about it now */
				return false;
		}

		game.togglePathChoosingMode(new SpellCastingSolver<I, Color>(game, player, spell, false));
		return true;
	}

	/** @return Whether it was handled */
	public static <I extends ILevelIdentifier> boolean resolvePathChoosingMode(final GDXGame<I> game) {
		final PathChoosingMode throwMode = game.getThrowMode();
		final PathChoosingSolver solver = throwMode == null ? null : throwMode.getSolver();
		if (throwMode == null || solver == null) {
			Global.errLog(Tags.GAME,
					"Unexpected state in " + GameInputProcessor.class.getSimpleName() + "::resolveThrowModeOnCaster");
			return false;
		}
		final Object source = solver.getSource();
		final Coord impactPoint = throwMode.impactPoint;
		final IAnimate doer = solver.getDoer();
		assert doer.isPlayer();
		final IAnimate target = UnsafeMapCell.getWalker(doer.getLevel().getMapCellAt(impactPoint));
		if (target != null && solver.requiresConfirmationWhenAppliedAt(target) && source instanceof DistanceItem) {
			final List<IColoredString<Color>> text = Lists.<IColoredString<Color>>newArrayListWithExpectedSize(1);
			text.add(IColoredString.Impl.<Color>create(
					game.getMessages().areYouSureYouWantToThrowCastOn(doer, (DistanceItem) source, target)));
			/* Ask confirmation */
			final YesNoPanel panel = new YesNoPanel(game, game.getMenusManager().getInGamePanelWidth(), text) {
				@Override
				protected void yes() {
					close(true);
				}

				@Override
				protected void no() {
					close(false);
				}

				@Override
				protected void back() {
					close(false);
				}

				private void close(boolean doIt) {
					/* Close this menu */
					game.getMenusManager().closeAnyMenu();
					if (doIt)
						/* End throw mode */
						game.getExtras().resolvePathChoosingMode();
				}
			};
			game.getMenusManager().openPanelAtMapWhat(panel, true, Direction.NONE);
		} else {
			game.getExtras().resolvePathChoosingMode();
		}
		return true;
	}

	private static int getNumericValueOfFfoo(int keycode) {
		switch (keycode) {
		case Keys.F1:
			return 1;
		case Keys.F2:
			return 2;
		case Keys.F3:
			return 3;
		case Keys.F4:
			return 4;
		case Keys.F5:
			return 5;
		case Keys.F6:
			return 6;
		case Keys.F7:
			return 7;
		case Keys.F8:
			return 8;
		case Keys.F9:
			return 9;
		default:
			return -1;
		}
	}
}
