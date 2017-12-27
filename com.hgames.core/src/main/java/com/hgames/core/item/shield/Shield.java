package com.hgames.core.item.shield;

import com.hgames.core.Utils;
import com.hgames.core.item.ArmorOrShield;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemWithRunics;

/**
 * @author smelC
 */
public interface Shield extends Item, ItemWithRunics, ArmorOrShield {

	public ShieldKind getShieldKind();

	@Override
	public Shield deepClone();

	/**
	 * @author smelC
	 */
	public static enum ShieldKind {
		LIGHT_WOOD_SHIELD, MIDDLE_WOOD_SHIELD, HEAVY_METAL_SHIELD;

		public int getDefense() {
			switch (this) {
			case MIDDLE_WOOD_SHIELD:
				return 4;
			case LIGHT_WOOD_SHIELD:
				return 2;
			case HEAVY_METAL_SHIELD:
				return 6;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public float getRangedDefense() {
			switch (this) {
			case MIDDLE_WOOD_SHIELD:
				return 0.3f;
			case LIGHT_WOOD_SHIELD:
				return 0.5f;
			case HEAVY_METAL_SHIELD:
				return 0.7f;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public int getRunicsLikeliness() {
			switch (this) {
			case HEAVY_METAL_SHIELD:
			case LIGHT_WOOD_SHIELD:
			case MIDDLE_WOOD_SHIELD:
				return 33;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public ItemCategory getItemCategory() {
			switch (this) {
			case HEAVY_METAL_SHIELD:
				return ItemCategory.HEAVY;
			case LIGHT_WOOD_SHIELD:
				return ItemCategory.LIGHT;
			case MIDDLE_WOOD_SHIELD:
				return ItemCategory.MIDDLE;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public boolean isMetallic() {
			switch (this) {
			case HEAVY_METAL_SHIELD:
				return true;
			case LIGHT_WOOD_SHIELD:
			case MIDDLE_WOOD_SHIELD:
				return false;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

	/**
	 * @author smelC
	 */
	public static enum ShieldActionKind {
		WIELD, UNEQUIP, DROP;
	}

}
