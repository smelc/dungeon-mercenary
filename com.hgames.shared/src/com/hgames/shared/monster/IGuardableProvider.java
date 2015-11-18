package com.hgames.shared.monster;

import org.eclipse.jdt.annotation.Nullable;

/**
 * Stuff that is worth guarding.
 * 
 * @author Clément Hurlin
 */
public interface IGuardableProvider {

	/**
	 * @return The element to guard, or {@code null} if none or if not worth
	 *         guarding now.
	 */
	public @Nullable IGuardable toIGuardable();

}
