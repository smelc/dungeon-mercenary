package com.hgames.shared.attack;

import com.hgames.shared.Game;
import com.hgames.shared.level.Level;

/**
 * @author smelC
 * @param <T>
 */
public class NopAttackSolver<T, U extends IAttacker> extends IAttackSolver.Skeleton<T, U> {

	public NopAttackSolver(Game<T> game, Level<T> level, U attacker) {
		super(game, level, attacker);
	}

	@Override
	public void solve() {
		/* Nothing to do */
	}

}
