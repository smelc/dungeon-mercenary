package com.hgames.shared.item;

import java.util.List;

/**
 * Interface for objets whose {@link Item#eligibleToReceiveRunics()} returns
 * {@code true}.
 * 
 * @author smelC
 */
public interface ItemWithRunics extends Item {

	/**
	 * @return The level of the vanilla (i.e. boost) runic.
	 */
	public int getVanillaLevel();

	/**
	 * @param includeVanilla
	 *            Whether to include the vanilla runic.
	 * @return The runics that {@code this} contains in a stable order.
	 */
	public List<IRunic> getOrderedRunics(boolean includeVanilla);

}
