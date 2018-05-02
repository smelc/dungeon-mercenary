package com.hgames.core.item;

import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * A solver to drop an item.
 * 
 * @author smelC
 * 
 * @param <T>
 *            The type of color
 */
public final class DropSolver<I extends ILevelIdentifier, T> extends ItemSolver<I, T, Item> {

	public DropSolver(Game<I, T> game, IAnimate ae, Item item, boolean shouldSuggestPanelShortcut) {
		super(game, ae, item, shouldSuggestPanelShortcut);
	}

	@Override
	public void solve() {
		drop();
	}
}