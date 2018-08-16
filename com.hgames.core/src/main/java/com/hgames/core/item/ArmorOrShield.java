package com.hgames.core.item;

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
	@Deprecated
	public int getDefense();

	/**
	 * @return The defense that this armor/shield provides, including the
	 *         vanilla runic. At least 0 (despite negative enchantments).
	 */
	@Deprecated
	public int getTotalDefense();

}
