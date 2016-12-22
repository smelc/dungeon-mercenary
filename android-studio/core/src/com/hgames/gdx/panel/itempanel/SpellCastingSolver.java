package com.hgames.gdx.panel.itempanel;

import com.hgames.shared.Game;
import com.hgames.shared.attack.ISpell;
import com.hgames.shared.attack.ISpellSolver;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.item.ThrowableItemSolver;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * @param <U>
 *            The type of colors
 */
public class SpellCastingSolver<U> extends ThrowableItemSolver<U, ISpell> {

	public SpellCastingSolver(Game<U> game, IAnimate ae, ISpell item) {
		super(game, ae, item);
	}

	@Override
	public void doThrow(Coord where) {
		final ISpellSolver<U> solver = new ISpellSolver.Impl<U>(game, ae, attacked, item);
		solver.solve();
	}

	@Override
	public boolean mayAffect(IMapCell mc) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void solve() {
		// TODO Auto-generated method stub

	}

}
