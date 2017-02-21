package com.hgames.core.dm.item;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.color.IFGColorProvider;
import com.hgames.core.dm.game.GameExtras.ShortcutSuggestionKind;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;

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
		LIFE(new ImmutableIColor(22, 205, 0)), HEALTH(new ImmutableIColor(255, 0, 0)), TELEPATHY(
				new ImmutableIColor(25, 75, 215)), FURY(
						new ImmutableIColor(94, 0, 73)), NEGATION(new ImmutableIColor(25, 75, 215));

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
		public boolean shouldAutoPick() {
			return true;
		}

		@Override
		public String toString() {
			return pkind.toString();
		}
	}
}
