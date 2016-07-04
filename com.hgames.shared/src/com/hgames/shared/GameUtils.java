package com.hgames.shared;

import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.level.Level;

import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;

/**
 * A class to weightwatcher {@link Game}.
 * 
 * @author smelC
 */
public class GameUtils<T> {

	protected final Game<T> game;

	GameUtils(Game<T> game) {
		this.game = game;
	}

	/**
	 * @param c
	 * @return The coordinate corresponding to {@code c}, according to the
	 *         portion of the map being shown now; in SquidLib's coordinates
	 *         ((0,0) is top left). It may be negative if it is not being shown
	 *         now.
	 * 
	 *         <p>
	 *         Or {@code null} if unavailable.
	 *         <p>
	 */
	public/* @Nullable */Coord absoluteToSquidMapViewPort(Coord c) {
		final Level<?> current = game.getCurrentLevel();
		return current == null ? null : current.absoluteToSquidMapViewPort(c);
	}

	public boolean isLost() {
		/*
		 * We avoid allocating an Iterator. This method is called quite often.
		 */
		final int bound = game.players.size();
		for (int i = 0; i < bound; ++i) {
			final IAnimateElement player = game.players.get(i);
			if (!player.isDead())
				return false;
		}
		return true;
	}

	public boolean isInThrowMode() {
		return game.throwMode != null;
	}

	public void turnThrowModeOFF() {
		game.toggleThrowMode(null);
	}

	public void resolveThrowMode() {
		final ThrowMode throwMode = game.getThrowMode();
		if (throwMode == null) {
			Global.log(Tags.GAME, "Requesting to end the 'throw' mode, but it isn't ON", true);
			return;
		}

		if (throwMode.solver == null) {
			assert false;
			Global.log(Tags.GAME, "Avoiding an NPE on an empty solver when resolving the 'throw' mode", true);
			return;
		}

		if (throwMode.throwEndPoint != null) {
			throwMode.solver.doThrow(throwMode.throwEndPoint);
		}

		turnThrowModeOFF();
	}

	/**
	 * @param layer
	 * @param where
	 * @param new_
	 *            An absolute coordinate
	 */
	void setMeanColorInLayer(T[][] layer, Coord where, T new_) {
		final Coord vp = absoluteToSquidMapViewPort(where);
		if (!DungeonUtility.inLevel(layer, vp))
			/* Not in the viewport */
			return;
		final T in = layer[vp.x][vp.y];
		layer[vp.x][vp.y] = (in == null) ? new_ : game.colorCenter.mean(in, new_);
	}

	/**
	 * @param layer
	 * @param where
	 * @param new_
	 *            An absolute coordinate
	 */
	void setColorInLayer(T[][] layer, Coord where, T new_) {
		final Coord vp = absoluteToSquidMapViewPort(where);
		if (!DungeonUtility.inLevel(layer, vp))
			/* Not in the viewport */
			return;
		layer[vp.x][vp.y] = new_;
	}

}
