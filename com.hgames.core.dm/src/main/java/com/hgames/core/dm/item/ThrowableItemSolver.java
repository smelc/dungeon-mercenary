package com.hgames.core.dm.item;

import java.util.Set;

import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;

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
public abstract class ThrowableItemSolver<U, T extends ThrowableOrSpellItem> extends ItemSolver<U, T>
		implements com.hgames.core.dm.PathChoosingSolver {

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
	@Override
	public abstract void doThrow(Coord[] beam, Coord where);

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

	@Override
	public int getMaxDistance() {
		return getDoer().getRace().getThrowDistance();
	}

	@Override
	public final IAnimate getDoer() {
		return ae;
	}

	@Override
	public final boolean showPath() {
		return true;
	}

	@Override
	public boolean mayRequireConfirmation() {
		return true;
	}

}
