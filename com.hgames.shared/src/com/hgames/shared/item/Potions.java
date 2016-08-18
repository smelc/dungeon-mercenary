package com.hgames.shared.item;

import java.util.EnumMap;

import com.hgames.shared.item.Potion.PotionKind;

/**
 * Constant potions, with quantity 1; to save kittens.
 * 
 * @author smelC
 */
public class Potions {

	private static final EnumMap<PotionKind, Potion> POTIONS = new EnumMap<PotionKind, Potion>(
			PotionKind.class);

	static {
		for (PotionKind pk : PotionKind.values())
			POTIONS.put(pk, new Potion.Impl(pk, 1));
	}

	public static Potion getReadOnly(PotionKind pk) {
		return POTIONS.get(pk);
	}

}
