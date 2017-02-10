package com.hgames.core.dm.attack;

/**
 * @author smelC
 * 
 * @param <T>
 *            The type of colors.
 */
public interface ISpellSolver<T> extends IAttackSolver<T> {

	/**
	 * This method should only be called after {@link #solve()}.
	 * 
	 * @return Whether the spell was cast.
	 */
	public boolean wasCast();

}
