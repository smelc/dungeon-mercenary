package com.hgames.core.dm.item.armor;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.item.ArmorOrShield;
import com.hgames.core.dm.item.CurseAffectedAction;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.ItemWithRunics;

import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public interface Armor extends Item, ItemWithRunics, ArmorOrShield {

	public ArmorKind getArmorKind();

	/**
	 * @author smelC
	 */
	public static enum ArmorKind {
		BANDED_MAIL, CHAIN_MAIL, LEATHER, PLATE, STUDDED_LEATHER, SPLINT_MAIL;

		/**
		 * @return The defense that this kind of armor provides.
		 */
		/*
		 * If this method is changed, beware that other methods in this class
		 * depend on it.
		 */
		public int getDefense() {
			switch (this) {
			case BANDED_MAIL:
				return 7;
			case CHAIN_MAIL:
				return 5;
			case LEATHER:
				return 3;
			case PLATE:
				return 11;
			case STUDDED_LEATHER:
				return 4;
			case SPLINT_MAIL:
				return 9;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public float getDamageMultiplier() {
			/* So that plate reduces damages by 75% */
			return getDefense() * 0.069f;
		}

		public ItemCategory getItemCategory() {
			final int defense = getDefense();
			if (defense <= 5)
				return ItemCategory.LIGHT;
			else if (defense <= 9)
				return ItemCategory.MIDDLE;
			else
				return ItemCategory.HEAVY;
		}

		public int getRunicsLikeliness() {
			/* Plate has the smallest chance to be runic: 12% chance */
			final int result = 100 - (getDefense() * 8);
			assert result <= 100;
			assert 0 <= result;
			/* defense */
			return Math.max(0, result);
		}

		public Armor.ArmorKind getRandom(RNG rng, ItemCategory category) {
			return rng.getRandomElement(getAll(category));
		}

		public boolean isMetallic() {
			switch (this) {
			case BANDED_MAIL:
			case CHAIN_MAIL:
			case PLATE:
			case SPLINT_MAIL:
				return true;
			case LEATHER:
			case STUDDED_LEATHER:
				return false;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public static List<Armor.ArmorKind> getAll(ItemCategory category) {
			final List<Armor.ArmorKind> result = new ArrayList<ArmorKind>(3);
			for (Armor.ArmorKind ak : values()) {
				if (ak.getItemCategory() == category)
					result.add(ak);
			}
			return result;
		}
	}

	/**
	 * @author smelC
	 */
	public static enum ArmorActionKind implements CurseAffectedAction {
		EQUIP, UNEQUIP, DROP;

		@Override
		public boolean forbiddenWhenCursed() {
			switch (this) {
			case DROP:
			case UNEQUIP:
				return true;
			case EQUIP:
				return false;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

}
