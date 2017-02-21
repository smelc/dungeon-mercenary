package com.hgames.core.dm.item;

import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;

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