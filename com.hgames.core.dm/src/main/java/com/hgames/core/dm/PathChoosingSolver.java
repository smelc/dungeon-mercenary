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

	// FIXME CH Rename me into getDoer()
	public IAnimate getThrower();

	// FIXME CH Rename me into getMaxDistance()
	public int getThrowDistance();

	/**
	 * Use to determine the default target.
	 */
	public abstract PathChoosingSolver.ThrowableOrSpellTarget getTargetKind();

	public boolean throwOrBeamIsOnlyStoppedByWalls();

	// FIXME CH Rename me
	public abstract boolean requiresConfirmationWhenCastOrThrownAtItself();

	public abstract boolean mayRequireConfirmation();

	public abstract String getCancelMessage(IMessages msgs);

	/**
	 * @return The source thing that allows this solver to run. For example, it
	 *         is the spell to cast when this is a spell casting solver. Or null
	 *         if unapplicable.
	 */
	public /* @Nullable */ Object getSource();

	public enum ThrowableOrSpellTarget {
		ENEMY, ALLY, ALLY_OR_ITSELF, BURIED, DESCRIPTIBLE
	}

}
