package com.hgames.gdx.panel.itempanel;

import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.attack.ISpell;
import com.hgames.shared.attack.ISpell.BeamSpellKind;
import com.hgames.shared.attack.ISpellSolver;
import com.hgames.shared.attack.SpellPreview;
import com.hgames.shared.attack.SpellSolver;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.item.ThrowableItemSolver;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 * @param <U>
 *            The type of colors
 */
public final class SpellCastingSolver<U> extends ThrowableItemSolver<U, ISpell> {

	public SpellCastingSolver(Game<U> game, IAnimate ae, ISpell item) {
		super(game, ae, item);
	}

	/**
	 * {@inheritDoc}
	 * 
	 * The player can change level in this call!
	 */
	@Override
	public final void doThrow(Coord[] beam, Coord where) {
		final ISpellSolver<U> solver = new SpellSolver<U>(game, ae, where, item, beam);
		solver.solve();
		game.resolve(solver, true);
	}

	@Override
	public final boolean mayAffect(IMapCell mc) {
		return SpellPreview.mayAffect(item, ae, mc);
	}

	@Override
	public final void solve() {
		assert false;
		Global.errLog(Tags.GAME, getClass().getSimpleName() + "::solve should not be called");
	}

	@Override
	public final boolean throwOrBeamIsOnlyStoppedByWalls() {
		final BeamSpellKind bsk = item.getSpellKind().toBeamSpellKind();
		/*
		 * If not a beam spell, it is stopped by usual things (animates,
		 * barrels)
		 */
		return bsk == null ? false : bsk.isBeamUnstoppable();
	}

	@Override
	public final /* @Nullable */ Direction[] getAffectedDirections() {
		return null;
	}

	@Override
	public final ThrowableOrSpellTarget getTargetKind() {
		return item.getSpellKind().getTargetKind();
	}
}
