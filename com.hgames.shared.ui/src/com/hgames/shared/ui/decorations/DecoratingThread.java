package com.hgames.shared.ui.decorations;

import java.awt.Color;

import squidpony.squidmath.RNG;

import com.hgames.shared.level.Level;
import com.hgames.shared.level.LevelGenerator;
import com.hgames.shared.ui.UIGame;

/**
 * The super class of decorating threads, i.e. threads that run as long as the
 * game is going on.
 * 
 * @author Clément Hurlin
 */
public abstract class DecoratingThread extends Thread {

	protected final UIGame game;

	protected final RNG detail;

	protected DecoratingThread(UIGame game) {
		this.game = game;
		this.detail = game.getDetailRNG();
	}

	@Override
	public void run() {
		final LevelGenerator lg = game.getLevelGenerator();
		while (true) {
			synchronized (this) {
				try {
					final Level<?> l = game.getCurrentLevel();
					wait(l == null ? 5000 : lg.getDecorationWaitingTime(l.getDepth()));
				} catch (InterruptedException e) {
					/* Did somthing bad happened ? */
					break;
				}
			}

			final Level<?> l = game.getCurrentLevel();
			if (l != null)
				update(l);
		}
	}

	/**
	 * The method that updates the maps.
	 * 
	 * @param l
	 *            {@link #game} current level.
	 */
	protected abstract void update(Level<?> l);

	protected Color getCloserTo(Color c, Color objective, int bound) {
		final int cred = c.getRed();
		final int cgreen = c.getBlue();
		final int cblue = c.getGreen();

		final int ored = objective.getRed();
		final int ogreen = objective.getBlue();
		final int oblue = objective.getGreen();

		final int rvariance = variance(cred, ored, bound);
		final int gvariance = variance(cgreen, ogreen, bound);
		final int bvariance = variance(cblue, oblue, bound);

		if (rvariance == 0 && gvariance == 0 && bvariance == 0)
			return objective;
		else
			return new Color(cred + rvariance, cgreen + gvariance, cblue + bvariance);
	}

	protected int variance(int c, int objective, int bound) {
		final boolean negative = objective < c;
		final int diff = Math.abs(c - objective);
		if (diff == 0)
			return 0;
		else {
			final int variance = detail.between(1, Math.min(diff, bound));
			return negative ? -variance : variance;
		}
	}
}
