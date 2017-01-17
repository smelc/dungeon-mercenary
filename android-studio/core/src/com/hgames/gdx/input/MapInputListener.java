package com.hgames.gdx.input;

import java.util.Queue;

import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.panel.textandchoices.YesNoPanel;
import com.hgames.shared.Global;
import com.hgames.shared.SerifFontUser;
import com.hgames.shared.SizeManager;
import com.hgames.shared.Tags;
import com.hgames.shared.ThrowMode;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.item.ThrowableItemSolver;
import com.hgames.shared.level.Level;

import squidpony.ColoredStringList;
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
	public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
		if (!game.isPlayerTurn() && !game.extras.isLost()) {
			GameInputProcessor.handleNotPlayerTurn(game);
			return false;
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

		final SizeManager szm = game.getSizeManager();
		final int x = xToSquidMapCell(szm, current, fx);
		final int y = yToSquidMapCell(szm, current, fy);
		/*
		 * Both x and y can be negative when this is called from the info or
		 * status panel.
		 */

		if (Global.DEBUG && DungeonUtility.inLevel(current.grid.map, x, y)) {
			switch (current.grid.map[x][y].getMapCellKind()) {
			case CHASM:
			case FLOOR:
				final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) current.grid.map[x][y];
				final IAnimate ae = stack.getWalker();
				if (ae != null)
					game.writeInInfoPanel(ae.toString(), null);
				break;
			case WALL:
				break;
			}
		}

		/*
		 * Normal handler now: look where is the click w.r.t to the player, and
		 * do the appropriate move
		 */

		if (!game.isPlayerTurn()) {
			Global.infoLog(Tags.INPUT, "Not handling map touch up while it's not the player's turn");
			return;
		}

		if (!game.isPlayerTurn())
			return;
		final IAnimate player = game.getPlayerWhoseTurnIsNext();
		final int px = player.getX();
		final int py = player.getY();

		if (x == px && y == py) {
			/* A click on the player */
			touchUpOnPlayer(player);
			return;
		} else {
			if (game.extras.isInThrowMode()) {
				if (Buttons.RIGHT == button) {
					/* Cancel throw */
					game.extras.turnThrowModeOFF();
				} else
					game.extras.resolveThrowMode();
			} else {
				final Direction d = Direction.getDirection(x - px, y - py);
				if (d != Direction.NONE)
					game.tryMove(player, d, GameInputProcessor.getMoveOption(), false);
				/* else should not happen */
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
		if (!game.extras.isInThrowMode())
			return false;

		final Level<?> current = game.getCurrentLevel();
		if (!canTranslateXorY(current))
			return false;

		final SizeManager szm = game.getSizeManager();

		final int x = xToSquidMapCell(szm, current, fx);
		final int y = yToSquidMapCell(szm, current, fy);

		if (!current.grid.isInGrid(x, y))
			/* Should not happen, but hey */
			return false;

		if (!game.isPlayerTurn()) {
			assert false;
			return false;
		}

		final IAnimate thrower = game.getPlayerWhoseTurnIsNext();

		final ThrowMode throwMode = game.getThrowMode();
		assert throwMode != null;
		if (throwMode == null)
			return false;

		final Queue<Coord> line = Bresenham.line2D(thrower.toCoord(), Coord.get(x, y));

		throwMode.set(thrower, line);
		game.putMapsForPlayers(true);
		game.requestRendering();

		return true;
	}

	/**
	 * Simulates a touch down, whereas the event comes from another UI element
	 * than the map
	 * 
	 * @param screenXPos
	 *            The position of the caller, screen-wise.
	 * @param screenYPos
	 *            The position of the caller, screen-wise.
	 */
	public void touchUpFromTheOutside(float screenXPos, float screenYPos, InputEvent event, float fx,
			float fy, int pointer, int button) {
		final float mx = game.getPosition(GDXGame.UIElement.MAP, true);
		if (mx < 0)
			return;
		final float my = game.getPosition(GDXGame.UIElement.MAP, true);
		if (my < 0)
			return;
		final float simulatedx = (screenXPos - mx) + fx;
		final float simulatedy = (screenYPos - my) + fy;
		touchUp(event, simulatedx, simulatedy, pointer, button);
	}

	private void touchUpOnPlayer(IAnimate player) {
		if (game.extras.isInThrowMode()) {
			GameInputProcessor.resolveThrowModeOnCaster(game);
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
		final int vvcm = szm.getVisibleVerticalCellsOfMap(current.height);
		final int up = MathUtils.floor(gdxy);
		/*
		 * libgdx's position is bottom-left relative. But in SquidLib, cells
		 * coordinates are top-left relative. Hence:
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
