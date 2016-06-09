package com.hgames.shared.move;

import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimateElement;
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
	public boolean special;

	private MoveOption(boolean dash, boolean special) {
		this.dash = dash;
		this.special = special;
	}

	public static /* @Nullable */ MoveOption of(boolean dash, boolean special) {
		return dash || special ? new MoveOption(dash, special) : null;
	}

	public static int dashMalus(IAnimateElement ae) {
		int result = 0;
		final Inventory inventory = ae.getInventory();
		if (inventory != null) {
			final ItemWithRunics first = inventory.getFirstHand();
			if (first != null)
				result += dashMalus(first);
			final ItemWithRunics snd = inventory.getFirstHand();
			if (first != null)
				result += dashMalus(snd);
		}
		return result;
	}

	public static int dashMalus(ItemWithRunics iwr) {
		switch (iwr.getIWRKind()) {
		case ARMOR:
			final IArmor a = (IArmor) iwr;
			return a.getArmorKind().getItemCategory() == ItemCategory.HEAVY ? 1 : 0;
		case SHIELD:
			final Shield s = (Shield) iwr;
			return s.getShieldKind().getItemCategory() == ItemCategory.HEAVY ? 1 : 0;
		case WEAPON:
			return 0;
		}
		throw Utils.newUnmatchedISE(iwr.getIWRKind());
	}
}
