package com.hgames.core.dm.item;

import java.util.EnumMap;

import com.hgames.core.dm.item.Potion.PotionKind;

/**
 * Constant potions, with quantity 1; to save kittens.
 * 
 * @author smelC
 */
public class Potions {

	private static final EnumMap<PotionKind, Potion> POTIONS = new EnumMap<PotionKind, Potion>(
			PotionKind.class);

	static {
		for (PotionKind k : PotionKind.values())
			POTIONS.put(k, new Potion.Impl(k));
	}

	public static Potion getReadOnly(PotionKind k) {
		return POTIONS.get(k);
	}

}
