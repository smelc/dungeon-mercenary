package com.hgames.gdx.input;

import java.util.List;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.Global;
import com.hgames.shared.SizeManager;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.level.Level;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author Clément Hurlin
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
		final int vcells = szm.getVerticalVisibleCells();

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
			final IStackedGridElements[][] map = l.getGrid().getMap();
			{
				final int w = map.length;
				if (w <= x) {
					warnX(x);
					return;
				}
				final int h = w == 0 ? 0 : map[0].length;
				if (h <= y) {
					warnY(y);
					return;
				}
			}

			final IStackedGridElements sge = l.getGrid().getMap()[x][y];
			if (sge.isWall())
				return;
			final IStackedGridElements.Stackable stack = (IStackedGridElements.Stackable) sge;
			IAnimateElement ae = stack.getRider();
			if (ae == null)
				ae = stack.getWalker();
			if (ae == null)
				return;
			game.writeInInfoPanel(ae.toString(), null);
			return;
		}

		/*
		 * Normal handler: look where is the click w.r.t to the player, and do
		 * the appropriate move
		 */
		if (!game.isPlayerTurn())
			return;

		final List<IAnimateElement> players = game.getPlayers(true);
		if (players.isEmpty())
			return;
		final IAnimateElement player = players.get(0);
		final int px = player.getX();
		final int py = player.getY();

		if (x == px && x == py || (player.toCoord().isAdjacent(Coord.get(x, y)))) {
			/* A click on the player */
			touchUpOnPlayer(player);
			return;
		}

		final Direction d = Direction.getDirection(x - px, y - py);
		if (d == Direction.NONE)
			/* Should not happen */
			return;
		else
			game.tryMove(player, d);
	}

	@Override
	public boolean scrolled(InputEvent event, float x, float y, int amount) {
		game.openResumeSaveQuitMenu(amount < 0 ? Direction.DOWN : Direction.UP);
		return true;
	}

	private void touchUpOnPlayer(IAnimateElement player) {
		if (!game.isInventoryOpen())
			game.openInventory(player);
	}

	private void warnX(int x) {
		System.out
				.println(String.format("Erroneous grid X-location in %s: %d", getClass().getSimpleName(), x));
	}

	private void warnY(int y) {
		System.out
				.println(String.format("Erroneous grid Y-location in %s: %d", getClass().getSimpleName(), y));
	}

}
