package com.hgames.shared.item;

import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IColorProvider;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public interface Shield extends Item, ItemWithRunics {

	/**
	 * @return The defense that this armor provides, including the vanilla
	 *         runic. At least 0 (despite negative enchantments).
	 */
	public int getTotalDefense();

	public ShieldKind getShieldKind();

	/**
	 * @return The number of runics on this weapon. Does not count the vanilla
	 *         runic.
	 */
	public int nbRunics();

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
	public class Impl extends Item.Skeleton implements Shield {

		protected final ShieldKind shieldKind;

		protected final/* @Nullable */IRunics runics;

		private static final long serialVersionUID = -5604242722171043515L;

		public Impl(ShieldKind shieldKind, /* @Nullable */IRunics runics) {
			this.shieldKind = shieldKind;
			this.runics = runics;
		}

		@Override
		public char toDraw() {
			return '●';
		}

		@Override
		public boolean eligibleToReceiveRunics() {
			return true;
		}

		@Override
		public/* @Nullable */IRunics getRunics() {
			return runics;
		}

		@Override
		public Shield addRunics(IRunics runics) {
			if (this.runics == null)
				return new Impl(shieldKind, runics);
			else
				return new Impl(shieldKind, this.runics.addRunics(runics));
		}

		@Override
		public <T> IColoredString<IColor> presentInInventory(HColorCenter<T> cc, IMessages msg) {
			final IColoredString<IColor> result = IColoredString.Impl.create();
			result.append(toDraw(), cc.toIColor(cc.getColor(this)));
			result.append(" ", null);
			final IRunic vanilla = runics == null ? null : runics.getVanillaRunic();
			result.append(msg.someShieldKind(vanilla == null ? 0 : vanilla.getLevel(), shieldKind), null);
			presentNonVanillaRunics(msg, result, runics);
			return result;
		}

		@Override
		public final ItemKind getItemKind() {
			return ItemKind.SHIELD;
		}

		@Override
		public IColorProvider.Kind getColorProviderKind() {
			return IColorProvider.Kind.ITEM;
		}

		@Override
		public ShieldKind getShieldKind() {
			return shieldKind;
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
		public int nbRunics() {
			return runics == null ? 0 : Utils.size(runics.getNonVanillaRunics());
		}

		@Override
		public boolean shouldAutoPick() {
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
			return result.toString();
		}

	}

}
