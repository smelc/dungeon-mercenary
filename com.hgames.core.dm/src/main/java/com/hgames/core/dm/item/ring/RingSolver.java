package com.hgames.core.dm.item.ring;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.ItemSolver;

/**
 * @author smelC
 * @param <U>
 *            The type of colors.
 */
public abstract class RingSolver<U> extends ItemSolver<U, Ring> {

	protected final RingActionKind action;

	public RingSolver(Game<U> game, IAnimate ae, Ring item, RingActionKind action,
			boolean shouldSuggestPanelShortcut) {
		super(game, ae, item, shouldSuggestPanelShortcut);
		this.action = action;
	}

	@Override
	public void solve() {
		switch (action) {
		case DROP:
			super.drop();
			return;
		case UNEQUIP:
			super.unequip();
			return;
		case EQUIP:
			/* Maybe it opens the unequip menu */
			equip();
			return;
		}
		throw Utils.newUnmatchedISE(action);
	}

	protected abstract void equip();

}
