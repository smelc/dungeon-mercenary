package com.hgames.gdx.dm.input;

import java.util.List;

import com.badlogic.gdx.input.GestureDetector.GestureAdapter;
import com.hgames.core.dm.Global;
import com.hgames.core.dm.SizeManager;
import com.hgames.core.dm.grid.DrawOptions;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.level.Level;
import com.hgames.gdx.dm.GDXGame;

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
		this.zoomSession = new ZoomSession();
		this.panSession = new PanSession();
	}

	@Override
	public boolean fling(float velocityX, float velocityY, int button) {
		/*
		 * At some point in the past, we were opening the Resume/Save/Quit menu.
		 * But it was messing up with pan detection, hence the ON/OFF button was
		 * added.
		 */
		return false;
	}

	@Override
	public boolean zoom(float initialDistance, float distance) {
		if (game.getInputService().isInputIgnored())
			return false;

		if (Global.DEBUG)
			Global.infoLog(SquidTags.LAYOUT, "Receiving ZOOM request: " + initialDistance + "," + distance);

		zoomSession.init(initialDistance);

		final int diff = (int) Math.floor(Math.abs(initialDistance - distance));
		final int chunks = diff / 30;

		final int cellSizeInitially = zoomSession.cellSizeInitially;

		if (Global.DEBUG)
			Global.infoLog(SquidTags.LAYOUT, "Cell size before zoom: " + cellSizeInitially);

		final int cellSizeNow = game.getSizeManager().cellPixelsHeight;

		if (Global.DEBUG)
			Global.infoLog(SquidTags.LAYOUT, "Cell size now: " + cellSizeNow);

		final int cellSizeAccordingToCurrentZoom = cellSizeInitially
				+ (chunks) * (distance < initialDistance ? -1 : 1);

		if (Global.DEBUG)
			Global.infoLog(SquidTags.LAYOUT,
					"Cell size according to current zoom: " + cellSizeAccordingToCurrentZoom);

		if (cellSizeNow != cellSizeAccordingToCurrentZoom) {
			if (game.acceptsCellSize(cellSizeAccordingToCurrentZoom)) {
				if (Global.DEBUG)
					Global.infoLog(SquidTags.LAYOUT,
							"Changing cell size to " + cellSizeAccordingToCurrentZoom);
				game.handleCellSize(cellSizeAccordingToCurrentZoom);
			} else if (Global.DEBUG)
				Global.infoLog(SquidTags.LAYOUT,
						"Cannot change cell size to " + cellSizeAccordingToCurrentZoom);
		}

		return true;
	}

	@Override
	public boolean pan(float x, float y, float deltaX, float deltaY) {
		if (game.getInputService().isInputIgnored())
			return false;

		final List<IAnimate> living = game.getPlayers(true);
		if (living.isEmpty())
			return false;

		final Level<?> l = game.getCurrentLevel();
		if (l == null)
			return false;

		final SizeManager szm = game.getSizeManager();

		final IAnimate ae = living.get(0);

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
		final int cellSize = szm.cellPixelsHeight / 3;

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
				yoffset = (panSession.deltay < 0 ? 1 : -1) * (absdy / cellSize);
			}
		}

		// Gdx.app.log(Tags.ANIMATIONS, "xoffset,yoffset: " + xoffset + "," +
		// yoffset);

		final int destx = panSession.initx + xoffset;
		final int desty = panSession.inity + yoffset;

		// Gdx.app.log(Tags.ANIMATIONS, "destx,desty: " + destx + "," + desty);

		if (l.grid.isInGrid(destx, desty)) {
			game.putMaps(true, DrawOptions.create(ae.getLevel(), Coord.get(destx, desty), ae, false,
					game.shouldShowBurieds(), game.getStatusPanelHighlight()));
			return true;
		} else
			return false;
	}

	@Override
	public boolean panStop(float x, float y, int pointer, int button) {
		if (game.getInputService().isInputIgnored())
			/* Not sure about this one */
			return false;

		if (0 < panSession.lastPanMsTime) {
			/* Mark session as closed */
			panSession.lastPanMsTime = 0;
			panSession.lastPanStop = System.currentTimeMillis();

			final List<IAnimate> living = game.getPlayers(true);
			final Level<?> l = game.getCurrentLevel();
			if (!living.isEmpty() && l != null) {
				final IAnimate ae = living.get(0);
				game.putMaps(true,
						DrawOptions.create(game.getCurrentLevel(),
								Coord.get(panSession.initx, panSession.inity), ae, false,
								game.shouldShowBurieds(), game.getStatusPanelHighlight()));
			}
		}

		return true;
	}

	@SuppressWarnings("unused")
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
		@SuppressWarnings("unused")
		long initialMsTime;

		void init(float initialDistanceToUse) {
			if (this.initialDistance != initialDistanceToUse) {
				/* Really init */
				this.initialDistance = initialDistanceToUse;
				this.cellSizeInitially = game.getSizeManager().cellPixelsHeight;
				this.initialMsTime = System.currentTimeMillis();
			}
		}
	}

	/**
	 * @author smelC
	 */
	private class PanSession {

		private long lastPanMsTime;

		@SuppressWarnings("unused")
		private long lastPanStop;

		private int initx;
		private int inity;

		private float deltax;
		private float deltay;

	}
}