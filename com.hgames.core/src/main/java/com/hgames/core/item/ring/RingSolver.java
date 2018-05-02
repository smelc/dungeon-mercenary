package com.hgames.core.item.ring;

import com.hgames.core.Utils;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.ItemSolver;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 * @param <U>
 *            The type of colors.
 */
public abstract class RingSolver<I extends ILevelIdentifier, U> extends ItemSolver<I, U, Ring> {

	protected final RingActionKind action;

	public RingSolver(Game<I, U> game, IAnimate ae, Ring item, RingActionKind action,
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
