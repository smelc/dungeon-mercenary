package com.hgames.core.item.armor;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.Utils;
import com.hgames.core.attack.IAttackSolver;
import com.hgames.core.item.ArmorOrShield;
import com.hgames.core.item.CurseAffectedAction;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemAction;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.ui.CommonMenuAction;
import com.hgames.lib.Exceptions;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public interface Armor extends Item, ItemWithRunics, ArmorOrShield {

	public ArmorKind getArmorKind();

	public int getMinDamageReduction(boolean includeVanilla);

	public int getMaxDamageReduction(boolean includeVanilla);

	public int getVanillaBoostDamagaReductionContrib();

	@Override
	public Armor deepClone();

	/**
	 * @author smelC
	 */
	public static enum ArmorKind {
		// Do not rename members, they are used in i18n
		BANDED_MAIL, CHAIN_MAIL, LEATHER, PLATE, STUDDED_LEATHER, SPLINT_MAIL;

		public boolean canBurn() {
			switch (this) {
			case BANDED_MAIL:
			case CHAIN_MAIL:
			case LEATHER:
			case PLATE:
			case SPLINT_MAIL:
			case STUDDED_LEATHER:
				return false;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		/** @return The defense that this kind of armor provides. */
		/*
		 * If this method is changed, beware that other methods in this class depend on
		 * it.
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

		public int getMinDamageReduction() {
			switch (this) {
			case CHAIN_MAIL:
			case BANDED_MAIL:
			case SPLINT_MAIL:
				return 3;
			case LEATHER:
			case STUDDED_LEATHER:
				return 1;
			case PLATE:
				return 5;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public int getMaxDamageReduction() {
			switch (this) {
			case LEATHER:
				return 1;
			case STUDDED_LEATHER:
				return 2;
			case CHAIN_MAIL:
				return 4;
			case BANDED_MAIL:
				return 5;
			case SPLINT_MAIL:
				return 6;
			case PLATE:
				return 8;
			}
			throw Utils.newUnmatchedISE(this);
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

		public Armor.ArmorKind getRandom(IRNG rng, ItemCategory category) {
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

		public int getEvasionMalus() {
			if (IAttackSolver.Skeleton.ARMOR_DECREASES_HIT_PROBABILITY.booleanValue()) {
				return 0;
			} else {
				switch (this) {
				case LEATHER:
				case STUDDED_LEATHER:
					assert !isMetallic();
					return 0;
				case CHAIN_MAIL:
					return 10;
				case BANDED_MAIL:
				case SPLINT_MAIL:
					return 20;
				case PLATE:
					return 30;
				}
				throw Utils.newUnmatchedISE(this);
			}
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
	public static enum ArmorActionKind implements CurseAffectedAction, ItemAction {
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
			throw Exceptions.newUnmatchedISE(this);
		}

		@Override
		public boolean forbiddenWhenDead() {
			switch (this) {
			case DROP:
			case EQUIP:
			case UNEQUIP:
				return true;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		@Override
		public boolean forbiddenWhenParalysed() {
			switch (this) {
			case DROP:
			case EQUIP:
			case UNEQUIP:
				return true;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		@Override
		public CommonMenuAction getCommonMenuAction() {
			switch (this) {
			case DROP:
				return CommonMenuAction.DROP;
			case EQUIP:
				return CommonMenuAction.EQUIP;
			case UNEQUIP:
				return CommonMenuAction.UNEQUIP;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

	}

}
