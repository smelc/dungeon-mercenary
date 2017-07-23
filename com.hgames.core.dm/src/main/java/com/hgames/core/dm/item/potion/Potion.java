package com.hgames.core.dm.item.potion;

import com.hgames.core.dm.Colors;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.game.GameExtras.ShortcutSuggestionKind;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.ItemAction;
import com.hgames.core.dm.item.ThrowableOrSpellItem;
import com.hgames.lib.color.IColor;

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
		// WHen adding Protection, make it possible for the Knight's inventory
		LIFE, HEALTH, FURY, TELEPATHY, MANY_COLORS, STONE_HEART, NEGATION;

		public char toDraw() {
			switch (this) {
			case HEALTH:
			case LIFE:
			case STONE_HEART:
				return '♥';
			case FURY:
			case MANY_COLORS:
			case TELEPATHY:
				return '♠';
			case NEGATION:
				return '♦';
			}
			throw Utils.newUnmatchedISE(this);
		}

		public IColor getIColor() {
			switch (this) {
			case FURY:
				return Colors.FURY;
			case HEALTH:
				return Colors.HEALTH;
			case LIFE:
				return Colors.LIFE;
			case MANY_COLORS:
				return com.hgames.lib.color.Colors.WHITE;
			case NEGATION:
				return Colors.NEGATION;
			case STONE_HEART:
				return Colors.STONE_HEART;
			case TELEPATHY:
				return Colors.TELEPATHY;
			}
			throw Utils.newUnmatchedISE(this);
		}

		/**
		 * @return The kind of potions that are generated really randomly.
		 */
		public static PotionKind[] getRandomOnes() {
			// FIXME CH Add MANY_COLORS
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
	public static enum PotionActionKind implements ItemAction {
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

		@Override
		public boolean forbiddenWhenDead() {
			switch (this) {
			case DRINK:
			case DROP:
			case THROW:
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}
}
