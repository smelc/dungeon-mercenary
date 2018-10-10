package com.hgames.core.item.armor;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.item.ArmorOrShield;
import com.hgames.core.item.CurseAffectedAction;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemAction;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.weapon.IDamage;
import com.hgames.core.ui.CommonMenuAction;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public interface Armor extends Item, ItemWithRunics, ArmorOrShield {

	public Armor addRunics(EnumMultiset<RunicKind> runics);

	public ArmorKind getArmorKind();

	public IDamage getDamageReduction();

	/** Alternative API to {@link IDamage} */
	public int getMinDamageReduction(boolean includeVanilla);

	/** Alternative API to {@link IDamage} */
	public int getMaxDamageReduction(boolean includeVanilla);

	public int getVanillaBoostDamagaReductionContrib();

	@Override
	public Armor deepClone();

	/**
	 * @author smelC
	 */
	public static enum ArmorKind {
		// Do not rename members, they are used in i18n
		CHAIN_MAIL, HAUBERK, LEATHER, MONSTER_ONLY, PLATE_ARMOR, STUDDED_LEATHER;

		public boolean canBurn() {
			switch (this) {
			case CHAIN_MAIL:
			case LEATHER:
			case MONSTER_ONLY:
			case STUDDED_LEATHER:
			case HAUBERK:
			case PLATE_ARMOR:
				return false;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		/** @return A 0 or negative int */
		public int getEvasionMalus() {
			switch (this) {
			case CHAIN_MAIL:
				return -3;
			case HAUBERK:
				return -4;
			case LEATHER:
				return -1;
			case MONSTER_ONLY:
				Global.errLog(Tags.GAME, "Evasion malus of monsters' armor should not be requested");
				return 0;
			case PLATE_ARMOR:
				return -4;
			case STUDDED_LEATHER:
				return -2;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		public ItemCategory getItemCategory() {
			switch (this) {
			case MONSTER_ONLY:
				Global.errLog(Tags.GAME, "Category of armor of monsters should not be requested");
				//$FALL-THROUGH$
			case LEATHER:
			case STUDDED_LEATHER:
				return ItemCategory.LIGHT;
			case CHAIN_MAIL:
				return ItemCategory.MIDDLE;
			case HAUBERK:
			case PLATE_ARMOR:
				return ItemCategory.HEAVY;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		public int getRunicsLikeliness() {
			switch (this) {
			case MONSTER_ONLY:
				return 0;
			case CHAIN_MAIL:
				return 30;
			case HAUBERK:
				return 15;
			case LEATHER:
			case STUDDED_LEATHER:
				return 50;
			case PLATE_ARMOR:
				return 5;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		public Armor.ArmorKind getRandom(IRNG rng, ItemCategory category) {
			return rng.getRandomElement(getAllPlayerArmorsInCategory(category));
		}

		public boolean isMetallic() {
			switch (this) {
			case CHAIN_MAIL:
			case HAUBERK:
			case PLATE_ARMOR:
				return true;
			case LEATHER:
			case MONSTER_ONLY:
			case STUDDED_LEATHER:
				return false;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public static List<Armor.ArmorKind> getAllPlayerArmorsInCategory(ItemCategory category) {
			final List<Armor.ArmorKind> result = new ArrayList<ArmorKind>(3);
			for (Armor.ArmorKind ak : values()) {
				if (ak != MONSTER_ONLY && ak.getItemCategory() == category)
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
