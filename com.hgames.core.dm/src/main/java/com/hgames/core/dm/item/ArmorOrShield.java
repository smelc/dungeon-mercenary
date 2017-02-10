package com.hgames.core.dm.item;

/**
 * The common interface between armors and shields.
 * 
 * @author smelC
 */
public interface ArmorOrShield extends ItemWithRunics {

	/**
	 * Do not use this one to compute hit probability, use
	 * {@link #getTotalDefense()} instead.
	 * 
	 * @return The defense that this armor/shield provides. This does NOT
	 *         include the effect of the vanilla runic.
	 */
	public int getDefense();

	/**
	 * @return The defense that this armor/shield provides, including the
	 *         vanilla runic. At least 0 (despite negative enchantments).
	 */
	public int getTotalDefense();

}
