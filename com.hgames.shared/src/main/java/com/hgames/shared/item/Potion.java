package com.hgames.shared.item;

import com.hgames.shared.GameExtras.ShortcutSuggestionKind;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IFGColorProvider;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
// FIXME CH Implement Potion with PotionKind
public interface Potion extends Item, ThrowableOrSpellItem {

	public PotionKind getPotionKind();

	/**
	 * @author smelC
	 */
	public static enum PotionKind {
		/* If you add a kind, consider extending getRandomOnes() below */
		/* Order is the one of presentation in the permanent inventory */
		LIFE(new IColor.Impl(22, 205, 0)), HEALTH(new IColor.Impl(255, 0, 0)), TELEPATHY(
				new IColor.Impl(25, 75, 215)), FURY(
						new IColor.Impl(94, 0, 73)), NEGATION(new IColor.Impl(25, 75, 215));

		private final IColor color;

		private PotionKind(IColor color) {
			this.color = color;
		}

		public char toDraw() {
			switch (this) {
			case HEALTH:
			case LIFE:
				return '♥';
			case FURY:
			case TELEPATHY:
				return '♠';
			case NEGATION:
				return '♦';
			}
			throw Utils.newUnmatchedISE(this);
		}

		public IColor getIColor() {
			return color;
		}

		/**
		 * @return The kind of potions that are generated really randomly.
		 */
		public static PotionKind[] getRandomOnes() {
			final PotionKind[] result = new PotionKind[3];
			result[0] = FURY;
			result[1] = TELEPATHY;
			result[2] = NEGATION;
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
		DRINK, THROW, DROP;

		public ShortcutSuggestionKind toShortcutSuggestionKind() {
			switch (this) {
			case DRINK:
				return ShortcutSuggestionKind.QUAFF;
			case DROP:
				return ShortcutSuggestionKind.DROP;
			case THROW:
				return ShortcutSuggestionKind.THROW;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

	/**
	 * The default implementation of potions.
	 * 
	 * @author smelC
	 */
	static final class Impl extends Item.Skeleton implements Potion {

		protected final PotionKind pkind;

		private static final long serialVersionUID = -6498261302491843405L;

		/**
		 * @param kind
		 *            The potion's kind
		 */
		public Impl(PotionKind kind) {
			this.pkind = kind;
		}

		@Override
		public final boolean eligibleToReceiveRunics() {
			return false;
		}

		@Override
		public final boolean eligibleToReceiveRune(RunicKind rk) {
			return false;
		}

		@Override
		public final/* @Nullable */IRunics getRunics() {
			return null;
		}

		@Override
		public final Item.ItemKind getItemKind() {
			return Item.ItemKind.POTION;
		}

		@Override
		public ToSIKind getThrowableItemKind() {
			return ToSIKind.POTION;
		}

		@Override
		public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
			return IFGColorProvider.FGColorProviderKind.POTION;
		}

		@Override
		public final PotionKind getPotionKind() {
			return pkind;
		}

		@Override
		public char toDraw() {
			return pkind.toDraw();
		}

		@Override
		public final boolean isMetallic() {
			return false;
		}

		@Override
		public <T> IColoredString<IColor> presentInInventory(HColorCenter<T> cc, IMessages msg, int count) {
			final IColoredString<IColor> buf = new IColoredString.Impl<IColor>();
			buf.append(toDraw(), cc.toIColor(cc.getFGColor(this)));
			buf.append(" ", null);
			buf.append(msg.xpotionsOf(count, getPotionKind()), null);
			return buf;
		}

		@Override
		public boolean shouldAutoPick() {
			return true;
		}

		@Override
		public String toString() {
			return pkind.toString();
		}
	}
}
