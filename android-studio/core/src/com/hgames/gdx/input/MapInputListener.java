package com.hgames.gdx.input;

import java.util.List;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.GameInputProcessor;
import com.hgames.shared.Global;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.SizeManager;
import com.hgames.shared.Tags;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.level.Level;

import squidpony.squidgrid.Direction;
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
				final Coord lastBotCellMapDrawn = l.getLastBotCellMapDrawn();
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
				final Coord lastBotCellMapDrawn = l.getLastBotCellMapDrawn();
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
		if (!game.isPlayerTurn() && !game.utils.isLost()) {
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

		/*
		 * Correct, because 'this' is a delegate of a listener that send only
		 * ints
		 */
		final int x = (int) fx;
		if (x < 0) {
			warnX(x);
			return;
		}
		final int y = (int) fy;
		/* y can be negative when this is called from the info panel */

		if (Global.DEBUG && 0 <= y) {
			final IStackedGridElements[][] map = l.grid.map;
			boolean valid = true;
			{
				final int w = map.length;
				if (w <= x) {
					valid = false;
					warnX(x);
				}
				final int h = w == 0 ? 0 : map[0].length;
				if (h <= y) {
					warnY(y);
					valid = false;
				}
			}

			if (valid && !map[x][y].isWall()) {
				final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) map[x][y];
				IAnimateElement ae = stack.getRider();
				if (ae == null)
					ae = stack.getWalker();
				if (ae != null)
					game.writeInInfoPanel(ae.toString(), null);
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

		final List<IAnimateElement> players = game.getPlayers(true);
		if (players.isEmpty())
			return;
		final IAnimateElement player = players.get(0);
		final int px = player.getX();
		final int py = player.getY();

		if ((x == px && y == py) || (player.toCoord().isAdjacent(Coord.get(x, y)))) {
			/* A click on the player */
			touchUpOnPlayer(player);
			return;
		}

		final Direction d = Direction.getDirection(x - px, y - py);
		if (d == Direction.NONE)
			/* Should not happen */
			return;
		else
			game.tryMove(player, d, GameInputProcessor.getMoveOption());
	}

	@Override
	public boolean scrolled(InputEvent event, float x, float y, int amount) {
		game.getMenusManager().openResumeSaveQuitMenu(amount < 0 ? Direction.DOWN : Direction.UP);
		return true;
	}

	@Override
	public boolean mouseMoved(InputEvent event, float x, float y) {
		return false;

		/* To have a pan-like answer: */

		// System.out.println("Mouse moved at " + x + "," + y);
		//
		// /* Valid casts, because we're behind a forwarder that sends only ints
		// */
		// final int ix = (int) x;
		// final int iy = (int) y;
		//
		// final Level<?> l = game.getCurrentLevel();
		// if (l == null || !l.grid.isInGrid(ix, iy))
		// /* Should not happen, but hey */
		// return false;
		//
		// game.putMaps(true, Coord.get(ix, iy),
		// game.getPlayers(false).get(0).getTeam());
		//
		// return true;
	}

	private void touchUpOnPlayer(IAnimateElement player) {
		final IGameMenusManager igmm = game.getMenusManager();
		if (!igmm.isInventoryOpen())
			igmm.openInventory(player);
	}

	private void warnX(int x) {
		Global.errLog(Tags.INPUT, "Erroneous grid X-location in " + getClass().getSimpleName() + ": " + x);
	}

	private void warnY(int y) {
		Global.errLog(Tags.INPUT, "Erroneous grid Y-location in " + getClass().getSimpleName() + ": " + y);
	}

}
