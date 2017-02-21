package com.hgames.core.dm.item;

import java.util.Set;

import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.messages.IMessages;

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

	protected ThrowableItemSolver(Game<U> game, IAnimate ae, T item, boolean shouldSuggestPanelShortcut) {
		super(game, ae, item, shouldSuggestPanelShortcut);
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
	 * @param impactPoint
	 * @return The covered area, or {@code null} if
	 *         {@link #getAffectedArea(Coord)} should be used. Implementations
	 *         returning something non-null are considered as "area of effect"
	 *         spells and so the preview is different.
	 */
	public /* @Nullable */ Set<Coord> getAffectedArea(Coord impactPoint) {
		return null;
	}

	/**
	 * Use to determine the default target.
	 */
	public abstract ThrowableOrSpellTarget getTargetKind();

	public int getThrowDistance() {
		return getThrower().getRace().getThrowDistance();
	}

	public IAnimate getThrower() {
		return ae;
	}

	public abstract String getCancelMessage(IMessages msgs);

	public abstract boolean requiresConfirmationWhenCastOrThrownAtItself();

	public enum ThrowableOrSpellTarget {
		ENEMY, ALLY, ALLY_OR_ITSELF, BURIED
	}

}
