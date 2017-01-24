package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.level.Level;

/**
 * The super class of solvers for stuff (items mainly, altars too).
 * 
 * @author smelC
 */
public abstract class StuffSolver<U, T> {

	protected final Game<U> game;
	protected final IAnimate ae;

	protected final T item;

	/**
	 * @param game
	 * @param ae
	 *            The element manipulating {@code item}.
	 * @param item
	 */
	public StuffSolver(Game<U> game, IAnimate ae, T item) {
		this.game = game;
		this.ae = ae;
		this.item = item;
	}

	public final T getSource() {
		return item;
	}

	/**
	 * It is this method's responsibility to close menus.
	 */
	public abstract void solve();

	protected boolean visibleByPlayers(IAnimate animate) {
		if (animate.isPlayer())
			return true;
		else {
			final Level<?> level = animate.getLevel();
			if (level == null)
				return false;
			else {
				final Boolean result = level.visibleByPlayersFOV(animate.getX(), animate.getY());
				return result == null ? false : result;
			}
		}

	}
}
