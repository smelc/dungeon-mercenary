package com.hgames.core.dm.attack;

import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.level.Level;

/**
 * @author smelC
 * 
 * @param <T>
 *            The type of colors.
 */
public abstract class BinaryAttackSolverSkeleton<T> extends IAttackSolver.Skeleton<T, IAnimate> {

	protected final IAnimate attacked;

	protected BinaryAttackSolverSkeleton(Game<T> game, Level<?> level, IAnimate attacker, IAnimate attacked) {
		super(game, level, attacker);
		this.attacked = attacked;
	}

	private Boolean isAttackedVisible;

	public final boolean isAttackedVisible() {
		if (isAttackedVisible == null) {
			/* Need to compute it */
			isAttackedVisible = attacked.isPlayer()
					|| Boolean.TRUE.equals(level.visibleByPlayersFOV(attacked.getX(), attacked.getY()));
			if (isAttackedVisible == null)
				isAttackedVisible = false;
			assert isAttackedVisible != null;
		}
		return isAttackedVisible;
	}

	public final boolean isAnyVisible() {
		return isAttackerVisible() || isAttackedVisible();
	}

}
