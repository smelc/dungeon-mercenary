package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.Potion.PotionKind;

import squidpony.squidmath.Coord;

/**
 * A solver to drop an item.
 * 
 * @author smelC
 * @param <T>
 */
public final class DropSolver<T> extends ItemSolver<T, Item> {
	public DropSolver(Game<T> game, IAnimateElement ae, Item item) {
		super(game, ae, item);
	}

	@Override
	public void solve() {
		drop();
	}

	@Override
	protected Item removeFromInventory() {
		switch (item.getItemKind()) {
		case ARMOR:
		case BOMB:
		case SHIELD:
		case WEAPON:
			return super.removeFromInventory();
		case POTION: {
			final PotionKind pk = ((Potion) item).getPotionKind();
			ae.getInventory().removeOne(pk);
			return new Potion.Impl(pk, 1);
		}
		case RUNIC: {
			final RunicKind rk = ((IRunic) item).getRunicKind();
			ae.getInventory().removeOne(rk);
			/* Drop only one on the floor */
			return new IRunic.Impl(1, rk);
		}
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	@Override
	public void doThrow(Coord where) {
		Global.log(Tags.GAME, "Unexpected state: DropSolver::doThrow()", true);
	}
}