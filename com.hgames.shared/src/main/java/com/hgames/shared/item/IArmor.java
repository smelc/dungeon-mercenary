package com.hgames.shared.item;

import java.util.ArrayList;
import java.util.List;

import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public interface IArmor extends Item, ItemWithRunics, ArmorOrShield {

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

		public IArmor.ArmorKind getRandom(RNG rng, ItemCategory category) {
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

		public static List<IArmor.ArmorKind> getAll(ItemCategory category) {
			final List<IArmor.ArmorKind> result = new ArrayList<ArmorKind>(3);
			for (IArmor.ArmorKind ak : values()) {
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

	/**
	 * The default implementation of {@link IArmor}.
	 * 
	 * @author smelC
	 */
	public static final class Impl extends Item.SkeletonWithRunics implements IArmor {

		protected final IArmor.ArmorKind ak;

		private static final long serialVersionUID = 8889054894741181685L;

		/**
		 * @param ak
		 *            The kind of this armor.
		 * @param runics
		 */
		public Impl(IArmor.ArmorKind ak, /* @Nullable */IRunics runics, boolean cursed) {
			super(runics, cursed);
			if (ak == null)
				throw new NullPointerException("Armor kind should not be null");
			this.ak = ak;
		}

		@Override
		public int getDefense() {
			return ak.getDefense();
		}

		@Override
		public int getTotalDefense() {
			return Math.max(getDefense() + getVanillaLevel(), 0);
		}

		@Override
		public final IArmor.ArmorKind getArmorKind() {
			return ak;
		}

		@Override
		public boolean isMetallic() {
			return ak.isMetallic();
		}

		@Override
		public char toDraw() {
			return Constants.ARMOR;
		}

		@Override
		public <T> IColoredString<IColor> presentInInventory(HColorCenter<T> cc, IMessages msg, int count) {
			final IColoredString<IColor> result = new IColoredString.Impl<IColor>();
			result.append(toDraw(), cc.toIColor(cc.getFGColor(this)));
			result.append(" ", null);

			result.append(
					Utils.capitalizeFirst(msg.someArmorKind(Item.Util.getLevel(this, RunicKind.VANILLA), ak)),
					null);

			presentNonVanillaRunics(msg, result, runics);

			return result;
		}

		@Override
		public final ItemWithRunicKind getIWRKind() {
			return ItemWithRunicKind.ARMOR;
		}

		@Override
		public boolean shouldAutoPick() {
			return true;
		}

		@Override
		public final IArmor curse() {
			return new Impl(ak, runics, true);
		}

		@Override
		public ItemWithRunics setRunics(/* @Nullable */ IRunics rs) {
			return new Impl(ak, rs, isCursed);
		}

		@Override
		public int hashCode() {
			final int prime = 31;
			int result = super.hashCode();
			result = prime * result + ((ak == null) ? 0 : ak.hashCode());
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
			if (ak != other.ak)
				return false;
			return true;
		}

		@Override
		public String toString() {
			return ak + (runics == null ? "" : runics.toString()) + (isCursed ? " (cursed)" : "");
		}
	}

}
