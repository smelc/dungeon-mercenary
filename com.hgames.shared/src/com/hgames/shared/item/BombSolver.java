package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.Bomb.BombActionKind;
import com.hgames.shared.level.Level;
import com.hgames.shared.scheduling.BombEvent;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class BombSolver<U> extends ItemSolver<U, Bomb> {

	protected final IAnimateElement planter;
	protected final BombActionKind bak;

	/**
	 * A fresh solver.
	 * 
	 * @param game
	 * @param item
	 * @param bak
	 */
	public BombSolver(Game<U> game, IAnimateElement planter, Bomb item, BombActionKind bak) {
		super(game, planter, item);
		this.planter = planter;
		this.bak = bak;
	}

	@Override
	public void solve() {
		switch (bak) {
		case ACTIVATE:
			final Coord where = ae.toCoord();
			final Level<?> dst = planter.getLevel();
			if (canDropAt(dst.grid.map, where)) {
				item.activate(where, false);
				@SuppressWarnings("unchecked")
				final Level<U> level = (Level<U>) planter.getLevel();
				game.getScheduler().schedule(new BombEvent<U>(game, level, item, false));
				super.drop();
			} else {
				/*
				 * Cannot drop where the player stands, hence not dropping. We
				 * don't want to drop some undefined place around him (as we do
				 * for classical dropping).
				 */
				game.writeInInfoPanel(game.getGlobal().messages.cannotDrop(item.getItemKind(), true), null);
			}
			return;
		case THROW:
			super.startThrow();
			return;
		case DROP:
			super.drop();
			return;
		}
		throw Utils.newUnmatchedISE(bak);
	}

	@Override
	public void doThrow(Coord where) {
		item.activate(where, true);
		removeFromInventory();
		@SuppressWarnings("unchecked")
		final Level<U> level = (Level<U>) planter.getLevel();
		game.getScheduler().schedule(new BombEvent<U>(game, level, item, true));
		game.rightAfterPlayerTurn(planter);
	}
}
