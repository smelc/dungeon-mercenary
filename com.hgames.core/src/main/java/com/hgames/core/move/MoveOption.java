package com.hgames.core.move;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.Item.ItemCategory;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.inventory.Inventory;
import com.hgames.core.item.shield.Shield;

/**
 * @author smelC
 */
public class MoveOption {

	public boolean dash;
	/** Left-hand special (left alt) */
	public boolean lspecial;
	/** Right-hand special (right alt) */
	public boolean rspecial;

	/** Ctrl */
	public boolean pullOrPush;

	private MoveOption(boolean dash, boolean lspecial, boolean rspecial, boolean pull) {
		this.dash = dash;
		this.lspecial = lspecial;
		this.rspecial = rspecial;
		this.pullOrPush = pull;
	}

	public boolean hasSpecial() {
		return lspecial || rspecial;
	}

	public static /* @Nullable */ MoveOption of(boolean dash, boolean lspecial, boolean rspecial,
			boolean pull) {
		return dash || lspecial || rspecial || pull ? new MoveOption(dash, lspecial, rspecial, pull) : null;
	}

	public static int dashMalus(IAnimate ae) {
		int result = 0;
		final Inventory inventory = ae.getInventory();
		if (inventory != null) {
			result += dashMalus(inventory.getFirstHand());
			result += dashMalus(inventory.getSecondHand());
			result += dashMalus(inventory.getWornArmor());
		}
		return result;
	}

	public static int dashMalus(/* @Nullable */ ItemWithRunics iwr) {
		if (iwr == null)
			return 0;
		switch (iwr.getIWRKind()) {
		case ARMOR:
			final Armor a = (Armor) iwr;
			return a.getArmorKind().getItemCategory() == ItemCategory.HEAVY ? 1 : 0;
		case SHIELD:
			final Shield s = (Shield) iwr;
			return s.getShieldKind().getItemCategory() == ItemCategory.HEAVY ? 1 : 0;
		case RING:
		case SPELL:
		case WEAPON:
			return 0;
		}
		throw Utils.newUnmatchedISE(iwr.getIWRKind());
	}
}
