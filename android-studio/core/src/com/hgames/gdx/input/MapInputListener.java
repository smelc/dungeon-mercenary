package com.hgames.gdx.input;

import java.util.Queue;

import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.GameInputProcessor;
import com.hgames.shared.Global;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.SizeManager;
import com.hgames.shared.Tags;
import com.hgames.shared.ThrowMode;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.level.Level;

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

	private MapInputListener(GDXGame game) {
		this.game = game;
	}

	/**
	 * @param g
	 * @return An input listener that appropriately forwards to an instance of
	 *         {@link MapInputListener}.
	 */
	public static HInputListener create(final GDXGame g) {
		final SizeManager szm = g.getSizeManager();

		/*
		 * FIXME CH Correct ? I believe the number of *MAPS* vcells is required
		 * here
		 */
		final int vcells = szm.getFullScreenVerticalCells();

		return new HInputListener.Default(szm, new MapInputListener(g)) {
			@Override
			protected int getVerticalNumberOfCells() {
				return vcells;
			}

			@Override
			protected int translateX(float x) {
				final Level<?> l = g.getCurrentLevel();
				if (l == null)
					/* Do not handle */
					return -1;
				final Coord lastBotCellMapDrawn = l.getLastBotLeftCellMapDrawn();
				if (lastBotCellMapDrawn == null)
					/* Do not handle */
					return -1;
				final int tx = super.translateX(x);
				final int result = tx + lastBotCellMapDrawn.x;
				/* Can be negative, meaning it should not be handled */
				return result;
			}

			@Override
			protected int translateY(float y) {
				final Level<?> l = g.getCurrentLevel();
				if (l == null)
					/* Do not handle */
					return -1;
				final Coord lastBotCellMapDrawn = l.getLastBotLeftCellMapDrawn();
				if (lastBotCellMapDrawn == null)
					/* Do not handle */
					return -1;
				final int ty = MathUtils.ceil(y / getCellHeight());
				final int result = lastBotCellMapDrawn.y - ty;
				/* Can be negative, meaning it should not be handled */
				return result;
			}
		};
	}

	@Override
	public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
		/*
		 * Beware that these receive coordinates that are not map relative,
		 * because it is called from InfoPanel and StatusPanel InputListeners.
		 * So you should not forward/use coordinates here.
		 */
		if (!game.isPlayerTurn() && !game.extras.isLost()) {
			GameInputProcessor.handleNotPlayerTurn(game);
			return false;
		}

		/* Because we want to receive touchUp */
		return true;
	}

	@Override
	public void touchUp(InputEvent event, float fx, float fy, int pointer, int button) {
		final Level<?> l = game.getCurrentLevel();
		if (l == null)
			/* Cannot do anything */
			return;

		final int x = MathUtils.round(fx);
		final int y = MathUtils.round(fy);
		/* y can be negative when this is called from the info panel */
		final boolean valid = DungeonUtility.inLevel(l.grid.map, x, y);
		if (!valid) {
			if (Global.DEBUG)
				Global.infoLog(Tags.INPUT, "Seeing an invalid coordinate in " + getClass().getSimpleName()
						+ "::touchUp: " + x + "," + y + "; but this is not a bug.");
			return;
		}

		if (Global.DEBUG) {
			switch (l.grid.map[x][y].getKind()) {
			case STACKABLE:
				final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) l.grid.map[x][y];
				IAnimateElement ae = stack.getRider();
				if (ae == null)
					ae = stack.getWalker();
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
		final IAnimateElement player = game.getPlayerWhoseTurnIsNext();
		final int px = player.getX();
		final int py = player.getY();

		if ((x == px && y == py) || (player.toCoord().isAdjacent(Coord.get(x, y)))) {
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
					game.tryMove(player, d, GameInputProcessor.getMoveOption());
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
	public boolean mouseMoved(InputEvent event, float x, float y) {
		if (!game.extras.isInThrowMode())
			return false;

		final Level<?> l = game.getCurrentLevel();
		if (l == null)
			return false;

		final int ix = MathUtils.round(x);
		final int iy = MathUtils.round(y);

		if (!l.grid.isInGrid(ix, iy))
			/* Should not happen, but hey */
			return false;

		if (!game.isPlayerTurn()) {
			assert false;
			return false;
		}

		final IAnimateElement thrower = game.getPlayerWhoseTurnIsNext();

		final ThrowMode throwMode = game.getThrowMode();
		assert throwMode != null;
		if (throwMode == null)
			return false;

		final Queue<Coord> line = Bresenham.line2D(thrower.toCoord(), Coord.get(ix, iy));

		throwMode.set(thrower, line);
		game.putMapsForPlayers(true);
		game.requestRendering();

		return true;
	}

	private void touchUpOnPlayer(IAnimateElement player) {
		final IGameMenusManager igmm = game.getMenusManager();
		if (!igmm.isInventoryOpen())
			igmm.openInventory(player);
	}

}
