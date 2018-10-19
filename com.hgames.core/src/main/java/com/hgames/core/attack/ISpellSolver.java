package com.hgames.core.attack;

import com.hgames.core.item.spell.Spell;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 * 
 * @param <T>
 *            The type of colors.
 */
public interface ISpellSolver<I extends ILevelIdentifier, T> extends IAttackSolver<I, T> {

	/** @return The spell being used */
	public Spell getSpell();

	/**
	 * This method should only be called after {@link #solve()}.
	 * 
	 * @return Whether the spell was cast.
	 */
	public boolean wasCast();

}
