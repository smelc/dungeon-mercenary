package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell;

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
public abstract class ThrowableItemSolver<U, T extends ThrowableItem> extends ItemSolver<U, T> {

	protected ThrowableItemSolver(Game<U> game, IAnimate ae, T item) {
		super(game, ae, item);
	}

	public abstract void doThrow(Coord where);

	public abstract boolean mayAffect(IMapCell mc);

	public IAnimate getThrower() {
		return ae;
	}
}
