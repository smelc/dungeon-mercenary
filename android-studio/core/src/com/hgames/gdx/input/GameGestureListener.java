package com.hgames.gdx.input;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.input.GestureDetector.GestureAdapter;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.SizeManager;
import com.hgames.shared.Tags;
import com.hgames.shared.grid.DrawOptions;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.level.Level;

import squidpony.SquidTags;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class GameGestureListener extends GestureAdapter {

	protected final GDXGame game;

	/**
	 * Offset done since the last zoom. A piece of 1 corresponds to a call to
	 * handleCellSizeOffset(true).
	 */
	protected int offset;

	protected final ZoomSession zoomSession;

	protected final PanSession panSession;

	public GameGestureListener(GDXGame game) {
		this.game = game;
		this.zoomSession = new ZoomSession(game);
		this.panSession = new PanSession();
	}

	@Override
	public boolean fling(float velocityX, float velocityY, int button) {
		final long now = System.currentTimeMillis();
		if (zoomSession.initialMsTime != 0 && Math.abs(now - zoomSession.initialMsTime) < 1000) {
			Gdx.app.log(Tags.ANIMATIONS, "Dismiss fling right after zoom");
			return false;
		}
		if (panSession.lastPanStop != 0 && Math.abs(now - panSession.lastPanStop) < 1000) {
			Gdx.app.log(Tags.ANIMATIONS, "Dismiss fling right after pan");
			return false;
		}

		final IGameMenusManager menusManager = game.getMenusManager();
		if (menusManager.isResumeSaveQuitMenuOpen())
			/* Close it */
			menusManager.closeResumeSaveQuitMenu();
		else
			/* Open it */
			menusManager.openResumeSaveQuitMenu(ofFling(velocityX, velocityY));

		/* It got handled */
		return true;
	}

	@Override
	public boolean zoom(float initialDistance, float distance) {
		Gdx.app.log(SquidTags.LAYOUT, "Receiving ZOOM request: " + initialDistance + "," + distance);

		zoomSession.init(initialDistance);

		final int diff = (int) Math.floor(Math.abs(initialDistance - distance));
		final int chunks = diff / 30;

		final int cellSizeInitially = zoomSession.cellSizeInitially;

		Gdx.app.log(SquidTags.LAYOUT, "Cell size before zoom: " + cellSizeInitially);

		final int cellSizeNow = game.getSizeManager().cellHeight;

		Gdx.app.log(SquidTags.LAYOUT, "Cell size now: " + cellSizeNow);

		final int cellSizeAccordingToCurrentZoom = cellSizeInitially
				+ (chunks) * (distance < initialDistance ? -1 : 1);

		Gdx.app.log(SquidTags.LAYOUT, "Cell size according to current zoom: " + cellSizeAccordingToCurrentZoom);

		if (cellSizeNow != cellSizeAccordingToCurrentZoom) {
			if (game.getSizeManager().acceptsCellSize(game, cellSizeAccordingToCurrentZoom)) {
				Gdx.app.log(SquidTags.LAYOUT, "Changing cell size to " + cellSizeAccordingToCurrentZoom);
				game.handleCellSize(cellSizeAccordingToCurrentZoom);
			} else
				Gdx.app.log(SquidTags.LAYOUT, "Cannot change cell size to " + cellSizeAccordingToCurrentZoom);
		}

		return true;
	}

	@Override
	public boolean pan(float x, float y, float deltaX, float deltaY) {
		final List<IAnimateElement> living = game.getPlayers(true);
		if (living.isEmpty())
			return false;

		final Level<?> l = game.getCurrentLevel();
		if (l == null)
			return false;

		final SizeManager szm = game.getSizeManager();

		final IAnimateElement ae = living.get(0);

		if (panSession.lastPanMsTime == 0) {
			/* Init session */
			panSession.lastPanMsTime = System.currentTimeMillis();
			panSession.initx = ae.getX();
			panSession.inity = ae.getY();
			panSession.deltax = 0;
			panSession.deltay = 0;
		}

		// Gdx.app.log(Tags.ANIMATIONS, "last deltas: " + panSession.deltax +
		// "," + panSession.deltay);

		panSession.deltax += deltaX;
		panSession.deltay += deltaY;

		// Gdx.app.log(Tags.ANIMATIONS, "new deltas: " + panSession.deltax + ","
		// + panSession.deltay);

		/* Using a third of the cell size, to allow a larger pan amplitude */
		final int cellSize = szm.cellHeight / 3;

		final int xoffset;
		{
			final int absdx = Math.abs((int) Math.floor(panSession.deltax));
			if (absdx < cellSize)
				/* Not enough */
				xoffset = 0;
			else {
				xoffset = (panSession.deltax < 0 ? -1 : 1) * (absdx / cellSize);
			}
		}

		final int yoffset;
		{
			final int absdy = Math.abs((int) Math.floor(panSession.deltay));
			if (absdy < cellSize)
				/* Not enough */
				yoffset = 0;
			else {
				/*
				 * Multiplier is inverted w.r.t 'x', to handle difference
				 * in-between libgdx coordinates and squid coordinates.
				 */
				yoffset = (panSession.deltax < 0 ? 1 : -1) * (absdy / cellSize);
			}
		}

		// Gdx.app.log(Tags.ANIMATIONS, "xoffset,yoffset: " + xoffset + "," +
		// yoffset);

		final int destx = panSession.initx + xoffset;
		final int desty = panSession.inity + yoffset;

		// Gdx.app.log(Tags.ANIMATIONS, "destx,desty: " + destx + "," + desty);

		if (l.grid.isInGrid(destx, desty)) {
			game.putMaps(true, DrawOptions.create(Coord.get(destx, desty), ae));
			return true;
		} else
			return false;
	}

	@Override
	public boolean panStop(float x, float y, int pointer, int button) {
		if (0 < panSession.lastPanMsTime) {
			/* Mark session as closed */
			panSession.lastPanMsTime = 0;
			panSession.lastPanStop = System.currentTimeMillis();

			final List<IAnimateElement> living = game.getPlayers(true);
			final Level<?> l = game.getCurrentLevel();
			if (!living.isEmpty() && l != null) {
				final IAnimateElement ae = living.get(0);
				game.putMaps(true, DrawOptions.create(Coord.get(panSession.initx, panSession.inity), ae));
			}
		}

		return true;
	}

	private static Direction ofFling(float x, float y) {
		if (Math.abs(y) < Math.abs(x))
			return 0 < x ? Direction.RIGHT : Direction.LEFT;
		else
			return 0 < y ? Direction.DOWN : Direction.UP;
	}

	/**
	 * @author smelC
	 */
	private class ZoomSession {

		float initialDistance;
		int cellSizeInitially;
		/** The time when {@link #cellSizeInitially} was set */
		long initialMsTime;

		ZoomSession(GDXGame g) {

		}

		void init(float initialDistance) {
			if (this.initialDistance != initialDistance) {
				/* Really init */
				this.initialDistance = initialDistance;
				this.cellSizeInitially = game.getSizeManager().cellHeight;
				this.initialMsTime = System.currentTimeMillis();
			}
		}
	}

	/**
	 * @author smelC
	 */
	private class PanSession {

		private long lastPanMsTime;

		private long lastPanStop;

		private int initx;
		private int inity;

		private float deltax;
		private float deltay;

	}
}