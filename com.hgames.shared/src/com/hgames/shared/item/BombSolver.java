package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.Utils;
import com.hgames.shared.item.Bomb.BombActionKind;
import com.hgames.shared.scheduling.BombEvent;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class BombSolver<U> extends ItemSolver<U, Bomb> {

	protected final BombActionKind bak;

	/**
	 * A fresh solver.
	 * 
	 * @param game
	 * @param item
	 * @param bak
	 */
	public BombSolver(Game<U> game, Bomb item, BombActionKind bak) {
		super(game, game.getPlayers(true).get(0), item);
		this.bak = bak;
	}

	@Override
	public void solve() {
		switch (bak) {
		case ACTIVATE:
			final Coord where = ae.toCoord();
			if (canDropAt(game.getCurrentLevel().grid.getMap(), where)) {
				item.activate(where);
				game.getScheduler().schedule(new BombEvent<U>(game, item));
				super.drop();
			} else {
				/*
				 * Cannot drop where the player stands, hence not dropping. We
				 * don't want to drop some undefined place around him (as we do
				 * for classical dropping)
				 */
				game.writeInInfoPanel(game.getGlobal().messages.cannotDrop(item.getItemKind(), true), null);
			}
			return;
		case DROP:
			super.drop();
			return;
		}
		throw Utils.newUnmatchedISE(bak);
	}

}
