package com.hgames.shared.move;

import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.IArmor;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.Item.ItemCategory;
import com.hgames.shared.item.ItemWithRunics;
import com.hgames.shared.item.Shield;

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
			final IArmor a = (IArmor) iwr;
			return a.getArmorKind().getItemCategory() == ItemCategory.HEAVY ? 1 : 0;
		case SHIELD:
			final Shield s = (Shield) iwr;
			return s.getShieldKind().getItemCategory() == ItemCategory.HEAVY ? 1 : 0;
		case SPELL:
		case WEAPON:
			return 0;
		}
		throw Utils.newUnmatchedISE(iwr.getIWRKind());
	}
}
