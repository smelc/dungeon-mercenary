package com.hgames.shared.item;

import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IColorProvider;
import com.hgames.shared.messages.IMessages;

import squidpony.IColorCenter;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public interface Potion extends Item {

	public PotionKind getPotionKind();

	/**
	 * @return The number of potions, in this... potion. Because potions can be
	 *         stacked.
	 */
	public int getQuantity();

	/**
	 * @author smelC
	 */
	public static enum PotionKind {
		/* If you add a kind, consider extending getRandomOnes() below */
		HEALTH, FURY, LIFE, TELEPATHY;

		public char toDraw() {
			switch (this) {
			case HEALTH:
			case LIFE:
				return '♥';
			case FURY:
				return '♠';
			case TELEPATHY:
				return '♠';
			}
			throw Utils.newUnmatchedISE(this);
		}

		public <T> T toColor(IColorCenter<T> cc) {
			final IColor c = toIColor();
			return cc.get(c.getRed(), c.getGreen(), c.getBlue());
		}

		public IColor toIColor() {
			switch (this) {
			case HEALTH:
				return new IColor.Impl(255, 0, 0);
			case FURY:
				return new IColor.Impl(94, 0, 73);
			case LIFE:
				return new IColor.Impl(22, 205, 0);
			case TELEPATHY:
				// lighter
				// return new IColor.Impl(44, 139, 205);
				// middle
				return new IColor.Impl(25, 75, 215);
			// darker
			// return new IColor.Impl(17, 28, 230);
			}
			throw Utils.newUnmatchedISE(this);
		}

		/**
		 * @return The kind of potions that are generated really randomly.
		 */
		public static PotionKind[] getRandomOnes() {
			final PotionKind[] result = new PotionKind[2];
			result[0] = FURY;
			result[1] = TELEPATHY;
			return result;
		}
	}

	/**
	 * Actions that are possible from the inventory.
	 * 
	 * @author smelC
	 */
	public static enum PotionActionKind {
		/* This order is the one of the corresponding buttons */
		DRINK, /* THROW, */ DROP
	}

	/**
	 * The default implementation of potions.
	 * 
	 * @author smelC
	 */
	static class Impl extends Item.Skeleton implements Potion {

		protected final PotionKind pKind;
		protected int quantity;

		private static final long serialVersionUID = -6498261302491843405L;

		/**
		 * @param pKind
		 *            The potion's kind
		 * @param quantity
		 */
		public Impl(PotionKind pKind, int quantity) {
			this.pKind = pKind;
			this.quantity = quantity;
		}

		@Override
		public final boolean eligibleToReceiveRunics() {
			return false;
		}

		@Override
		public final/* @Nullable */IRunics getRunics() {
			return null;
		}

		@Override
		public final Item addRunics(IRunics runics) {
			/* Should not happen */
			return this;
		}

		@Override
		public final Item.ItemKind getItemKind() {
			return Item.ItemKind.POTION;
		}

		@Override
		public IColorProvider.Kind getColorProviderKind() {
			return IColorProvider.Kind.POTION;
		}

		@Override
		public final PotionKind getPotionKind() {
			return pKind;
		}

		@Override
		public char toDraw() {
			return pKind.toDraw();
		}

		@Override
		public int getQuantity() {
			return quantity;
		}

		@Override
		public final boolean isMetallic() {
			return false;
		}

		@Override
		public <T> IColoredString<IColor> presentInInventory(HColorCenter<T> cc, IMessages msg) {
			final IColoredString<IColor> buf = new IColoredString.Impl<IColor>();
			buf.append(toDraw(), cc.toIColor(cc.getColor(this)));
			buf.append(" ", null);
			buf.append(msg.xpotionsOf(getQuantity(), getPotionKind()), null);
			return buf;
		}

		@Override
		public boolean shouldAutoPick() {
			return true;
		}

		@Override
		public String toString() {
			final StringBuilder result = new StringBuilder();
			result.append(pKind);
			result.append(" (");
			result.append(quantity);
			result.append(")");
			return result.toString();
		}
	}
}
