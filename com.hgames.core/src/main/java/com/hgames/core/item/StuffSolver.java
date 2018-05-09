package com.hgames.core.item;

import com.hgames.core.Solver;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * The super class of solvers for stuff (items mainly, altars too).
 * 
 * @author smelC
 */
public abstract class StuffSolver<I extends ILevelIdentifier, U, T> implements Solver {

	protected final Game<I, U> game;
	// FIXME CH Rename me to 'doer'
	protected final IAnimate ae;

	protected final T item;

	/**
	 * @param game
	 * @param ae
	 *            The element manipulating {@code item}.
	 * @param item
	 */
	public StuffSolver(Game<I, U> game, IAnimate ae, T item) {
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
	@Override
	public abstract void solve();

	protected boolean visibleByPlayers(IAnimate animate) {
		if (animate.isPlayer())
			return true;
		else {
			final Level<?, ?> level = animate.getLevel();
			return level != null && level.getFovService().visibleByPlayersFOV(animate.getX(), animate.getY());
		}

	}
}
