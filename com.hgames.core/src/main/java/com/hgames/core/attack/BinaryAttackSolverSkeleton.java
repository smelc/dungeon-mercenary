package com.hgames.core.attack;

import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;

/**
 * @author smelC
 * 
 * @param <T>
 *            The type of colors.
 */
public abstract class BinaryAttackSolverSkeleton<T> extends IAttackSolver.Skeleton<T, IAnimate> {

	protected final IAnimate attacked;

	protected BinaryAttackSolverSkeleton(Game<T> game, IAnimate attacker, IAnimate attacked) {
		super(game, attacker);
		this.attacked = attacked;
	}

	private Boolean isAttackedVisible;

	public final boolean isAttackedVisible() {
		if (isAttackedVisible == null) {
			/* Need to compute it */
			isAttackedVisible = attacked.isPlayer() || (attacked.hasLevel() && Boolean.TRUE
					.equals(attacked.getLevel().getFovService().visibleByPlayersFOV(attacked.getX(), attacked.getY())));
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
