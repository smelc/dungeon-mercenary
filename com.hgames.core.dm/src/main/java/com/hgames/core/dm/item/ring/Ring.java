package com.hgames.core.dm.item.ring;

import com.hgames.core.dm.item.ItemWithRunics;

/**
 * @author smelC
 */
public interface Ring extends ItemWithRunics {

	public Ring enchant(int amount);

	public int getAwarenessDistanceBonus();

	public int getStrengthDamageBonus();

	public int getSpecialAttackSuccessBonus();

	public int getToughnessDamageReduction();

	public int getVisionDistanceBonus();

	public RingKind getRingKind();

	@Override
	public Ring deepClone();

}
