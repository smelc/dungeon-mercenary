package com.hgames.core.dm.item.shield;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.color.IFGColorProvider;
import com.hgames.core.dm.grid.Constants;
import com.hgames.core.dm.item.ArmorOrShield;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.IRunics;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.ItemWithRunics;

/**
 * @author smelC
 */
public interface Shield extends Item, ItemWithRunics, ArmorOrShield {

	public ShieldKind getShieldKind();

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

	/**
	 * @author smelC
	 */
	public static class Impl extends Item.SkeletonWithRunics implements Shield {

		protected final ShieldKind shieldKind;

		private static final long serialVersionUID = -5604242722171043515L;

		public Impl(ShieldKind shieldKind, /* @Nullable */IRunics runics, boolean cursed) {
			super(runics, cursed);
			this.shieldKind = shieldKind;
		}

		@Override
		public char toDraw() {
			return Constants.SHIELD;
		}

		@Override
		public ItemWithRunics addToRunicKindLevel(RunicKind rk, int variation) {
			if (variation == 0 || rk == null)
				return this;
			else
				return new Shield.Impl(shieldKind,
						runics == null ? IRunics.Impl.of(rk, variation) : runics.addToKind(rk, variation),
						isCursed);
		}

		@Override
		public final ItemWithRunicKind getIWRKind() {
			return ItemWithRunicKind.SHIELD;
		}

		@Override
		public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
			return IFGColorProvider.FGColorProviderKind.ITEM;
		}

		@Override
		public ShieldKind getShieldKind() {
			return shieldKind;
		}

		@Override
		public int getDefense() {
			return shieldKind.getDefense();
		}

		@Override
		public int getTotalDefense() {
			return Math.max(0, getVanillaLevel() + shieldKind.getDefense());
		}

		@Override
		public boolean isMetallic() {
			return shieldKind.isMetallic();
		}

		@Override
		public boolean shouldAutoPick() {
			return true;
		}

		@Override
		public Shield curse() {
			return isCursed ? this : new Impl(shieldKind, runics, true);
		}

		@Override
		public int hashCode() {
			final int prime = 31;
			int result = super.hashCode();
			result = prime * result + ((shieldKind == null) ? 0 : shieldKind.hashCode());
			return result;
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (!super.equals(obj))
				return false;
			if (getClass() != obj.getClass())
				return false;
			Impl other = (Impl) obj;
			if (shieldKind != other.shieldKind)
				return false;
			return true;
		}

		@Override
		public String toString() {
			final StringBuilder result = new StringBuilder();
			result.append(shieldKind);
			if (runics != null) {
				result.append(" ");
				result.append(runics.toString());
			}
			if (isCursed)
				result.append(" (cursed)");
			return result.toString();
		}

	}

}
