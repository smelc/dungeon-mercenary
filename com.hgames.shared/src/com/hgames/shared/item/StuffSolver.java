package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.gridelement.IAnimateElement;

/**
 * The super class of solvers for stuff (items mainly, altars too).
 * 
 * @author smelC
 */
public abstract class StuffSolver<U, T> {

	protected final Game<U> game;
	protected final IAnimateElement ae;

	protected final T item;

	/**
	 * @param game
	 * @param ae
	 *            The element manipulating {@code item}.
	 * @param item
	 */
	public StuffSolver(Game<U> game, IAnimateElement ae, T item) {
		this.game = game;
		this.ae = ae;
		this.item = item;
	}

	/**
	 * It is this method's responsibility to close menus.
	 */
	public abstract void solve();
}
