package com.hgames.shared.item;

import com.hgames.shared.Utils;
import com.hgames.shared.item.Potion.PotionKind;

/**
 * Potions factory.
 * 
 * @author Clément Hurlin
 */
public class Potions {

	public static Potion newPotion(PotionKind kind, int quantity) {
		switch (kind) {
		case HEALTH:
			return newHealthPotion(quantity);
		case FURY:
			return newFuryPotion(quantity);
		}
		throw Utils.newUnmatchedISE(kind);
	}

	private static Potion newHealthPotion(int quantity) {
		return new Potion.Impl(PotionKind.HEALTH, quantity);
	}

	private static Potion newFuryPotion(int quantity) {
		return new Potion.Impl(PotionKind.FURY, quantity);
	}

}
