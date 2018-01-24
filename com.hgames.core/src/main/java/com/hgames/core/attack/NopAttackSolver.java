package com.hgames.core.attack;

import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.game.Game;

/**
 * @author smelC
 * @param <T>
 */
public final class NopAttackSolver<T, U extends IAttacker> extends IAttackSolver.Skeleton<T, U> {

	// Not that it should be serialized, but it could
	private static final long serialVersionUID = -5269060043540034872L;

	public NopAttackSolver(Game<T> game, U attacker) {
		super(game, attacker);
	}

	@Override
	public void solve() {
		/* Nothing to do */
	}

}
