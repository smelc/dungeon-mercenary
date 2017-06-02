package com.hgames.core.dm;

import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.messages.IMessages;

import squidpony.squidmath.Coord;

/**
 * A solver that can handle a request in the form of a beam and a destination
 * coordinate.
 * 
 * @author smelC
 */
public interface PathChoosingSolver {

	public abstract void doThrow(Coord[] beam, Coord where);

	public abstract boolean mayAffect(IMapCell mc);

	public IAnimate getDoer();

	public int getMaxDistance();

	/** @return Whether the path to the target should be shown. */
	public boolean showPath();

	/**
	 * Use to determine the default target.
	 */
	public abstract PathChoosingSolver.ThrowableOrSpellTarget getTargetKind();

	public boolean throwOrBeamIsOnlyStoppedByWalls();

	public abstract boolean requiresConfirmationWhenAppliedAtItself();

	public abstract String getCancelMessage(IMessages msgs);

	/**
	 * @return The source thing that allows this solver to run. For example, it
	 *         is the spell to cast when this is a spell casting solver. Or null
	 *         if unapplicable.
	 */
	public /* @Nullable */ Object getSource();

	public PathChoosingSolverKind getPathChoosingSolverKind();

	/**
	 * This method should only be called after {@link #doThrow(Coord[], Coord)}.
	 * 
	 * @return Whether {@link #getDoer()}'s turn should be consumed.
	 */
	public boolean isTurnConsumed();

	public enum ThrowableOrSpellTarget {
		ENEMY, ALLY, ALLY_OR_ITSELF, BURIED, DESCRIPTIBLE
	}

	public enum PathChoosingSolverKind {
		DESCRIPTION, BOMB_THROWER, POTION_THROWER,
		/** The kind corresponding to {@code SpellCastingSolver} */
		SPELL_CASTING,
	}
}
