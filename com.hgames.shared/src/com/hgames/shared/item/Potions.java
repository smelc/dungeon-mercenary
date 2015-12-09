package com.hgames.shared.item;

import com.hgames.shared.item.Potion.PotionKind;

/**
 * Potions factory.
 * 
 * @author Clément Hurlin
 */
public class Potions {

	public static Potion newPotion(PotionKind kind, int quantity) {
		return new Potion.Impl(kind, quantity);
	}

}
