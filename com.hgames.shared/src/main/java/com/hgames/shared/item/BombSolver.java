package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.Bomb.BombActionKind;
import com.hgames.shared.item.Bomb.BombKind;
import com.hgames.shared.level.Level;
import com.hgames.shared.scheduling.BombOrBarrelEvent;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * 
 * @param <U>
 *            The type of color
 */
public abstract class BombSolver<U> extends ThrowableItemSolver<U, Bomb> {

	protected final IAnimate planter;
	protected final BombActionKind bak;

	/**
	 * A fresh solver.
	 * 
	 * @param game
	 * @param item
	 * @param bak
	 */
	public BombSolver(Game<U> game, IAnimate planter, Bomb item, BombActionKind bak,
			boolean shouldSuggestPanelShortcut) {
		super(game, planter, item, shouldSuggestPanelShortcut);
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
				final Bomb clone = item.deepClone();
				clone.activate(where, false);
				@SuppressWarnings("unchecked")
				final Level<U> level = (Level<U>) planter.getLevel();
				game.getScheduler().schedule(new BombOrBarrelEvent<U>(game, level, clone));
				/* To turn off possible suggestion of 'drop' shortcut */
				shouldSuggestPanelShortcut = false;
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
			game.toggleThrowMode(this);
			return;
		case DROP:
			super.drop();
			return;
		}
		throw Utils.newUnmatchedISE(bak);
	}

	@Override
	public final boolean throwOrBeamIsOnlyStoppedByWalls() {
		/* Thrown potions are stopped by usual things (animates, barrels) */
		return false;
	}

	@Override
	public final ThrowableOrSpellTarget getTargetKind() {
		return ThrowableOrSpellTarget.ENEMY;
	}

	@Override
	/* Should be similar with DropSolver::removeFromInventory */
	protected Bomb removeFromInventory() {
		final BombKind k = item.getBombKind();
		ae.getInventory().removeOne(k);
		/* Drop only one on the floor */
		return Bombs.getReadOnly(k);
	}

}
