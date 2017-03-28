package com.hgames.core.dm.item.bomb;

import com.hgames.core.dm.PathChoosingSolver;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.ThrowableItemSolver;
import com.hgames.core.dm.item.bomb.Bomb.BombActionKind;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.scheduling.BombOrBarrelEvent;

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
				final Bomb clone = (Bomb) toPutOnFloorWhenDropping();
				clone.activate(where, false);
				@SuppressWarnings("unchecked")
				final Level<U> level = (Level<U>) planter.getLevel();
				game.getScheduler().schedule(new BombOrBarrelEvent<U>(game, level, clone));
				/* To turn off possible suggestion of 'drop' shortcut */
				shouldSuggestPanelShortcut = false;
				/* Will reuse 'clone' */
				super.drop();
			} else {
				/*
				 * Cannot drop where the player stands, hence not dropping. We
				 * don't want to drop some undefined place around him (as we do
				 * for classical dropping).
				 */
				game.getMessageService().write(game.getGlobal().messages.cannotDrop(item.getItemKind(), true));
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
	public final PathChoosingSolver.ThrowableOrSpellTarget getTargetKind() {
		return PathChoosingSolver.ThrowableOrSpellTarget.ENEMY;
	}

}
