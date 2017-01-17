package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.messages.IMessages;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * The generic specialization of {@link ItemSolver} for throwable items.
 * 
 * @author smelC
 * 
 * @param <U>
 *            The type of color
 * @param <T>
 *            The type of item
 */
public abstract class ThrowableItemSolver<U, T extends ThrowableOrSpellItem> extends ItemSolver<U, T> {

	protected ThrowableItemSolver(Game<U> game, IAnimate ae, T item) {
		super(game, ae, item);
	}

	/**
	 * @param beam
	 *            The beam of the throw. It stops at {@code where} if
	 *            {@link #throwOrBeamIsOnlyStoppedByWalls()} is {@code false},
	 *            otherwise it is the full beam chosen by the user.
	 * @param where
	 */
	public abstract void doThrow(Coord[] beam, Coord where);

	public abstract boolean mayAffect(IMapCell mc);

	public abstract boolean throwOrBeamIsOnlyStoppedByWalls();

	/**
	 * @return Directions affected around the impact point.
	 */
	public abstract /* @Nullable */ Direction[] getAffectedDirections();

	/**
	 * Use to determine the default target.
	 */
	public abstract ThrowableOrSpellTarget getTargetKind();

	public IAnimate getThrower() {
		return ae;
	}

	public abstract String getCancelMessage(IMessages msgs);

	public abstract boolean requiresConfirmationWhenCastOrThrownAtItself();

	public enum ThrowableOrSpellTarget {
		ENEMY, ALLY, ALLY_OR_ITSELF, BURIED
	}

}
