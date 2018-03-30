package com.hgames.gdx.closed.input;

import static com.hgames.gdx.closed.input.GameInputProcessor.INPUT_DEBUG;

import java.util.Queue;

import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.hgames.core.CurrentlyMoving;
import com.hgames.core.Global;
import com.hgames.core.InRightPartElement;
import com.hgames.core.PathChoosingMode;
import com.hgames.core.PathChoosingSolver.PathChoosingSolverKind;
import com.hgames.core.SizeManager;
import com.hgames.core.game.GameExtras;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.level.Level;
import com.hgames.core.level.LevelUtils;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.MenusManager;
import com.hgames.gdx.closed.panel.DescriptionPanel;
import com.hgames.gdx.closed.panel.DescriptionSolver;
import com.hgames.gdx.closed.panel.DescriptionSolver.ExplorePanel;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IPlayerService;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Bresenham;
import squidpony.squidmath.Coord;

/**
 * The keyboard/mouse listener for the part of the screen where the map is.
 * 
 * @author smelC
 */
public class MapInputListener extends InputListener {

	protected final GDXGame game;

	public MapInputListener(GDXGame game) {
		this.game = game;
	}

	@Override
	public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
		game.getCurrentlyMoving().setNotMoving();
	}

	@Override
	public boolean touchDown(InputEvent event, float fx, float fy, int pointer, int button) {
		if (!game.getPlayerService().isPlayerTurn() && !game.getExtras().isLost()) {
			GameInputProcessor.handleNotPlayerTurn(game);
			return false;
		}

		final Level<?> current = game.getCurrentLevel();
		if (!canTranslateXorY(current))
			/* Cannot do anything */
			return false;

		if (!game.getExtras().isInPathChoosingMode()) {
			final IPlayerService<IAnimate> ps = game.getPlayerService();
			assert ps.isPlayerTurn(); // by test above
			final IAnimate player = ps.getPlayerWhoseTurnItIs();
			assert player != null; // by test above
			final int px = player.getX();
			final int py = player.getY();

			final SizeManager szm = game.getSizeManager();
			final int x = xToSquidMapCell(szm, current, fx);
			final int y = yToSquidMapCell(szm, current, fy);

			final Direction d = Direction.getDirection(x - px, y - py);
			// d == NONE: touchDown on player
			if (d != Direction.NONE) {
				game.getCurrentlyMoving().setMoving(d);
				game.tryMove(player, d, GameInputProcessor.getMoveOption(game, player), false);
				if (INPUT_DEBUG.booleanValue())
					Global.infoLog(Tags.INPUT, "MIL::touchDown");
			}
		}

		/* Because we want to receive touchUp */
		return true;
	}

	@Override
	public void touchUp(InputEvent event, float fx, float fy, int pointer, int button) {
		final Level<?> current = game.getCurrentLevel();
		if (!canTranslateXorY(current))
			/* Cannot do anything */
			return;

		final CurrentlyMoving currentlyMoving = game.getCurrentlyMoving();
		currentlyMoving.setNotMoving();

		final SizeManager szm = game.getSizeManager();
		final int x = xToSquidMapCell(szm, current, fx);
		final int y = yToSquidMapCell(szm, current, fy);
		/*
		 * Both x and y can be negative when this is called from the info or status
		 * panel.
		 */

		if (Global.DEBUG && DungeonUtility.inLevel(current.grid.map, x, y)) {
			switch (current.grid.map[x][y].getMapCellKind()) {
			case CHASM:
			case FLOOR:
				final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) current.grid.map[x][y];
				final IAnimate ae = stack.getWalker();
				if (ae != null)
					game.getMessageService().write(ae.toString());
				break;
			case WALL:
				break;
			}
		}

		/*
		 * Normal handler now: look where is the click w.r.t to the player, and do the
		 * appropriate move
		 */

		final IPlayerService<IAnimate> ps = game.getPlayerService();
		if (!ps.isPlayerTurn()) {
			Global.infoLog(Tags.INPUT, "Not handling map touch up while it's not the player's turn");
			return;
		}

		final IAnimate player = ps.getPlayerWhoseTurnItIs();
		final int px = player.getX();
		final int py = player.getY();

		if (x == px && y == py) {
			/* A click on the player */
			touchUpOnPlayer(player);
			return;
		} else {
			final GameExtras<?> gextras = game.getExtras();
			if (game.getExtras().isInPathChoosingMode()) {
				if (Buttons.RIGHT == button) {
					/* Cancel throw */
					gextras.turnPathChoosingModeOFF();
				} else
					GameInputProcessor.resolvePathChoosingMode(game);
			}
		}
	}

	@Override
	public boolean scrolled(InputEvent event, float x, float y, int amount) {
		game.getMenusManager().openResumeSaveQuitMenu(amount < 0 ? Direction.DOWN : Direction.UP);
		return true;
	}

	@Override
	public boolean mouseMoved(InputEvent event, float fx, float fy) {
		final GameExtras<?> gextras = game.getExtras();
		gextras.clearHighlights();
		game.getCurrentlyMoving().setNotMoving();

		final Level<?> current = game.getCurrentLevel();
		if (!canTranslateXorY(current))
			return false;

		final int x, y;
		{
			final SizeManager szm = game.getSizeManager();
			x = xToSquidMapCell(szm, current, fx);
			y = yToSquidMapCell(szm, current, fy);
		}

		if (Global.EXTRA_DEBUG)
			game.getMessageService().write("Cell " + x + "," + y);

		final IMapCell mc = current.getMapCellAt(x, y);

		if (mc == null)
			/* Should not happen, but hey */
			return false;

		final IPlayerService<IAnimate> ps = game.getPlayerService();
		if (!ps.isPlayerTurn())
			return false;
		final IAnimate player = ps.getPlayerWhoseTurnItIs();

		if (gextras.isInPathChoosingMode()
				&& game.getThrowMode().getSolver().getPathChoosingSolverKind() != PathChoosingSolverKind.DESCRIPTION) {
			final PathChoosingMode throwMode = game.getThrowMode();
			assert throwMode != null;
			if (throwMode == null)
				return false;
			if (player.isDead())
				return false;

			final Queue<Coord> line = Bresenham.line2D(player.toCoord(), Coord.get(x, y));

			throwMode.set(game, player, line);
			game.putMapsForPlayersOnScreen();
			game.requestRendering();

			return true;
		} else {
			// Executing this block is OK when dead
			final MenusManager mm = game.getMenusManager();
			final Coord displayed = mm.getExploredCoordinate();
			if (displayed != null && (displayed.x != x || displayed.y != y)) {
				if (mm.isSomeMenuOpen()) {
					// An explored panel is shown already
					mm.closeAnyMenu();
					game.requestRendering();
				}
				/* else weird, but harmless */
			}

			final Coord mcCoord = Coord.get(x, y);

			{
				// Highlight
				final Level<Color> level = game.getCurrentLevel();
				if (level != null) {
					final InRightPartElement rpe = GameExtras.rightPartElementOf(game.getColorCenter(), level, mc,
							mcCoord, true);
					if (rpe != null)
						gextras.addHighLight(rpe);
				}
			}

			final Object toDescribe = LevelUtils.getToDescribe(mc);
			final boolean visible;
			if (toDescribe == null)
				visible = false;
			else {
				final Level<?> level = player.getLevel();
				visible = level == null ? false
						: (game.getGlobal().omniscient
								|| level.getFovService().visibleByPlayersFOV(x, y));
			}
			if (visible) {
				final ExplorePanel xpanel = DescriptionSolver.createExplorePanel(game, player, mc, mcCoord, false);
				if (xpanel == null)
					return false;
				else {
					DescriptionPanel.open(game, xpanel);
					return true;
				}
			}
			return false;
		}
	}

	/**
	 * Simulates a touch down/up, whereas the event comes from another UI element
	 * than the map
	 * 
	 * @param screenXPos
	 *            The position of the caller, screen-wise.
	 * @param screenYPos
	 *            The position of the caller, screen-wise.
	 */
	public void touchFromTheOutside(boolean downOrUp, float screenXPos, float screenYPos, InputEvent event, float fx,
			float fy, int pointer, int button) {
		final float mx = game.getPosition(GDXGame.UIElement.MAP, true);
		if (mx < 0)
			return;
		final float my = game.getPosition(GDXGame.UIElement.MAP, true);
		if (my < 0)
			return;
		final float simulatedx = (screenXPos - mx) + fx;
		final float simulatedy = (screenYPos - my) + fy;
		if (downOrUp)
			touchDown(event, simulatedx, simulatedy, pointer, button);
		else
			touchUp(event, simulatedx, simulatedy, pointer, button);
	}

	private void touchUpOnPlayer(IAnimate player) {
		assert !player.isDead();
		if (game.getExtras().isInPathChoosingMode()) {
			GameInputProcessor.resolvePathChoosingMode(game);
		} else {
			/* Nothing done for now */
		}
	}

	public static int xToSquidMapCell(SizeManager szm, Level<?> current, float x) {
		assert canTranslateXorY(current);
		final float gdxx = xToGdxMapCell(szm, x);
		final Coord lbt = current.getLastBotLeftCellMapDrawn();
		assert lbt != null;
		return MathUtils.floor(lbt.x + gdxx);
	}

	public static int yToSquidMapCell(SizeManager szm, Level<?> current, float y) {
		assert canTranslateXorY(current);
		final float gdxy = yToGdxMapCell(szm, y);
		final int vvcm = szm.getVisibleVerticalCellsOfMap(current.getHeight());
		final int up = MathUtils.floor(gdxy);
		/*
		 * libgdx's position is bottom-left relative. But in SquidLib, cells coordinates
		 * are top-left relative. Hence:
		 */
		final int intermediate = vvcm - up;
		final Coord lbt = current.getLastTopLeftCellMapDrawn();
		return lbt.y + intermediate;
	}

	public static float xToGdxMapCell(SizeManager szm, float x) {
		return x / szm.cellPixelsWidth;
	}

	public static float yToGdxMapCell(SizeManager szm, float y) {
		return y / szm.cellPixelsHeight;
	}

	public static boolean canTranslateXorY(Level<?> current) {
		return current != null && current.getLastBotLeftCellMapDrawn() != null;
	}

}
