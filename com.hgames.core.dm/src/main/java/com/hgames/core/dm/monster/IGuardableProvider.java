package com.hgames.core.dm.monster;



/**
 * Stuff that is worth guarding.
 * 
 * @author smelC
 */
public interface IGuardableProvider {

	/**
	 * @return The element to guard, or {@code null} if none or if not worth
	 *         guarding now.
	 */
	public/*@Nullable*/IGuardable toIGuardable();

}
