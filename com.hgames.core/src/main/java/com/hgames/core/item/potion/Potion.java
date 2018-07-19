package com.hgames.core.item.potion;

import com.hgames.core.Colors;
import com.hgames.core.Utils;
import com.hgames.core.game.GameExtras.ShortcutSuggestionKind;
import com.hgames.core.gridelement.fiddle.Fiddled;
import com.hgames.core.gridelement.fiddle.FiddledKind;
import com.hgames.core.item.DistanceItem;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemAction;
import com.hgames.core.status.BurntKind;
import com.hgames.core.ui.CommonMenuAction;
import com.hgames.lib.Arrays;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;

/**
 * @author smelC
 */
public enum Potion implements Fiddled, Item, DistanceItem {
	/* If you add a kind, consider extending getRandomOnes() below */
	/* Order is the one of presentation in the permanent inventory */
	// When adding Protection, make it possible for the Knight's inventory
	// Don't rename members, they are used in i18n
	LIFE, HEALTH, FURY, TELEPATHY, MANY_COLORS, STONE_HEART, NEGATION, POISON_IMMUNITY;

	@Override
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
		case POISON_IMMUNITY:
			return '♦';
		}
		throw Utils.newUnmatchedISE(this);
	}

	@Override
	public FGColorProviderKind getFGColorProviderKind() {
		return FGColorProviderKind.POTION;
	}

	@Override
	public Object toFGColorProvider() {
		return this;
	}

	@Override
	public boolean isItem() {
		return true;
	}

	@Override
	public boolean isTrap() {
		return false;
	}

	@Override
	public AITKind getAITKind() {
		return AITKind.ITEM;
	}

	@Override
	public BurntKind getBurntKind() {
		return BurntKind.ITEM;
	}

	@Override
	public FiddledKind getFiddledKind() {
		return FiddledKind.ITEM;
	}

	@Override
	public RightPartKind getRightPartKind() {
		return RightPartKind.ITEM;
	}

	@Override
	public ToDistanceItemKind getDistanceItemKind() {
		return ToDistanceItemKind.POTION;
	}

	@Override
	public boolean eligibleToReceiveRunics() {
		return false;
	}

	@Override
	public boolean eligibleToReceiveRune(RunicKind rk) {
		return false;
	}

	@Override
	public ItemKind getItemKind() {
		return ItemKind.POTION;
	}

	@Override
	public final boolean equipable() {
		return false;
	}

	@Override
	public boolean isCursed() {
		return false;
	}

	@Override
	public boolean isMetallic() {
		return false;
	}

	@Override
	public boolean isMeltable() {
		return false;
	}

	@Override
	public boolean canBurn() {
		// XXX CH Potion could explode instead
		return false;
	}

	@Override
	public boolean canRust() {
		return false;
	}

	@Override
	public boolean shouldAutoPick() {
		return true;
	}

	@Override
	public IRunics getRunics() {
		return null;
	}

	@Override
	public Potion deepClone() {
		return this;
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
		case POISON_IMMUNITY:
			return RunicKind.POISON.getColor();
		case STONE_HEART:
			return Colors.STONE_HEART;
		case TELEPATHY:
			return Colors.TELEPATHY;
		}
		throw Utils.newUnmatchedISE(this);
	}

	/** The potions that are generated really randomly. */
	public static final Potion[] RANDOM_ONES = new Potion[5];

	static {
		RANDOM_ONES[0] = FURY;
		RANDOM_ONES[1] = TELEPATHY;
		RANDOM_ONES[2] = NEGATION;
		RANDOM_ONES[3] = MANY_COLORS;
		RANDOM_ONES[4] = POISON_IMMUNITY;
		assert !Arrays.anyNull(RANDOM_ONES);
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
			throw Exceptions.newUnmatchedISE(this);
		}

		@Override
		public boolean forbiddenWhenDead() {
			switch (this) {
			case DRINK:
			case DROP:
			case THROW:
				return true;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		@Override
		public boolean forbiddenWhenParalysed() {
			switch (this) {
			case DRINK:
			case DROP:
			case THROW:
				return true;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		@Override
		public CommonMenuAction getCommonMenuAction() {
			switch (this) {
			case DROP:
				return CommonMenuAction.DROP;
			case DRINK:
			case THROW:
				return null;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

	}

}