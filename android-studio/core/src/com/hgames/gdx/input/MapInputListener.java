package com.hgames.gdx.input;

import squidpony.squidmath.Coord;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.SizeManager;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.level.Level;

/**
 * @author Clément Hurlin
 */
public class MapInputListener extends InputListener {

	protected final Game<?> game;

	private MapInputListener(Game<?> game) {
		this.game = game;
	}

	/**
	 * @param g
	 * @return An input listener that appropriately forwards to an instance of
	 *         {@link MapInputListener}.
	 */
	public static InputListener create(final Game<?> g) {
		final SizeManager szm = g.getSizeManager();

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

		if (Global.DEBUG) {
			/*
			 * Correct, because 'this' is a delegate of a listener that send
			 * only ints
			 */
			final int x = (int) fx;
			if (x < 0) {
				warnX(x);
				return;
			}
			final int y = (int) fy;
			if (y < 0) {
				warnY(y);
				return;
			}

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

			System.out.println("Receiving: " + x + "," + y);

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
		}
	}

	private void warnX(int x) {
		System.out.println(String
				.format("Erroneous grid X-location in %s: %d", getClass().getSimpleName(), x));
	}

	private void warnY(int y) {
		System.out.println(String
				.format("Erroneous grid Y-location in %s: %d", getClass().getSimpleName(), y));
	}

}
