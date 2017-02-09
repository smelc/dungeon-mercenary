package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.gridelement.IAnimate;

/**
 * A solver to drop an item.
 * 
 * @author smelC
 * 
 * @param <T>
 *            The type of color
 */
public final class DropSolver<T> extends ItemSolver<T, Item> {

	public DropSolver(Game<T> game, IAnimate ae, Item item, boolean shouldSuggestPanelShortcut) {
		super(game, ae, item, shouldSuggestPanelShortcut);
	}

	@Override
	public void solve() {
		drop();
	}
}