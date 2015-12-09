package com.hgames.shared.item;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IColorProvider;
import com.hgames.shared.messages.IMessages;

import squidpony.IColorCenter;
import squidpony.panel.IColoredString;

/**
 * @author Clément Hurlin
 */
public interface Potion extends Item {

	public PotionKind getPotionKind();

	/**
	 * @return The number of potions, in this... potion. Because potions can be
	 *         stacked.
	 */
	public int getQuantity();

	/**
	 * @author Clément Hurlin
	 */
	public static enum PotionKind {
		HEALTH, FURY, LIFE;

		public char toDraw() {
			switch (this) {
			case HEALTH:
			case LIFE:
				return '♥';
			case FURY:
				return '♠';
			}
			throw Utils.newUnmatchedISE(this);
		}

		public <T> T toColor(IColorCenter<T> cc) {
			switch (this) {
			case HEALTH:
				return cc.get(255, 0, 0);
			case FURY:
				return cc.get(94, 0, 73);
			case LIFE:
				return cc.get(22, 205, 0);
			}
			throw Utils.newUnmatchedISE(this);
		}

		/**
		 * @return The kind of potions that are generated really randomly.
		 */
		public static PotionKind[] getRandomOnes() {
			final PotionKind[] result = new PotionKind[1];
			result[0] = FURY;
			return result;
		}
	}

	/**
	 * Actions that are possible from the inventory.
	 * 
	 * @author Clément Hurlin
	 */
	public static enum PotionActionKind {
		/* This order is the one of the corresponding buttons */
		DRINK, /* THROW, */ DROP
	}

	/**
	 * The default implementation of potions.
	 * 
	 * @author Clément Hurlin
	 */
	static class Impl extends Item.Skeleton implements Potion {

		protected final PotionKind pKind;
		protected int quantity;

		private static final long serialVersionUID = -6498261302491843405L;

		protected Impl(PotionKind pKind, int quantity) {
			this.pKind = pKind;
			this.quantity = quantity;
		}

		@Override
		public final boolean eligibleToReceiveRunics() {
			return false;
		}

		@Override
		public final @Nullable IRunics getRunics() {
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
		public <T> IColoredString<IColor> presentInInventory(HColorCenter<T> cc, IMessages msg,
				boolean expandRunics) {
			final IColoredString<IColor> buf = new IColoredString.Impl<IColor>();
			buf.append(toDraw(), cc.toIColor(cc.getColor(this)));
			buf.append(" ", null);
			buf.append(msg.xpotionsOf(getQuantity(), getPotionKind()), null);
			return buf;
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
