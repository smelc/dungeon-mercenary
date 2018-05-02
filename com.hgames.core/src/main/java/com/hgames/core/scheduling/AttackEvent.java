package com.hgames.core.scheduling;

import com.hgames.core.attack.IAttackSolver;
import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.game.Game;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * An event that is also an attack solver.
 * 
 * @author smelC
 *
 * @param <T>
 * @param <U>
 */
public abstract class AttackEvent<I extends ILevelIdentifier, T, U extends IAttacker>
		extends IAttackSolver.Skeleton<I, T, U> implements IEvent {

	private static final long serialVersionUID = 4388350844782437664L;

	protected AttackEvent(Game<I, T> game, U attacker) {
		super(game, attacker);
	}

	@SuppressWarnings("unchecked")
	@Override
	public void setGame(Game<?, ?> game) {
		this.game = (Game<I, T>) game;
	}

}
