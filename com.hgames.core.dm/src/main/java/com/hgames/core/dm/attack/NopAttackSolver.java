package com.hgames.core.dm.attack;

import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.level.Level;

/**
 * @author smelC
 * @param <T>
 */
public class NopAttackSolver<T, U extends IAttacker> extends IAttackSolver.Skeleton<T, U> {

	public NopAttackSolver(Game<T> game, Level<?> level, U attacker) {
		super(game, level, attacker);
	}

	@Override
	public void solve() {
		/* Nothing to do */
	}

}
