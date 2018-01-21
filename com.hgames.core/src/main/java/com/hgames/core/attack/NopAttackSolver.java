package com.hgames.core.attack;

import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.game.Game;

/**
 * @author smelC
 * @param <T>
 */
public class NopAttackSolver<T, U extends IAttacker> extends IAttackSolver.Skeleton<T, U> {

	public NopAttackSolver(Game<T> game, U attacker) {
		super(game, attacker);
	}

	@Override
	public void solve() {
		/* Nothing to do */
	}

}
