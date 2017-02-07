package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.Bomb.BombKind;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.Potion.PotionKind;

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

	@Override
	protected Item removeFromInventory() {
		switch (item.getItemKind()) {
		case ARMOR:
		case SHIELD:
		case SPELL:
		case WEAPON:
			return super.removeFromInventory();
		case BOMB: {
			final BombKind k = ((Bomb) item).getBombKind();
			ae.getInventory().removeOne(k);
			return Bombs.getReadOnly(k);
		}
		case POTION: {
			final PotionKind k = ((Potion) item).getPotionKind();
			ae.getInventory().removeOne(k);
			return Potions.getReadOnly(k);
		}
		case RUNIC: {
			final RunicKind k = ((IRunic) item).getRunicKind();
			ae.getInventory().removeOne(k);
			/* Drop only one on the floor */
			return new IRunic.Impl(1, k);
		}
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}
}