package com.hgames.core.item.inventory;

import com.hgames.core.item.Item;
import com.hgames.core.messages.IMessages.Hands;

/**
 * The result of {@link IInventory#equip(Item)}. It doesn't contain an
 * unequipped field, since if unequipping is needed; it's done beforehand (i.e.
 * the equip method doesn't unequip anything to make space).
 * 
 * @author smelC
 * 
 * @see InventoryAddResult
 */
public final class InventoryEquipResult {

	/** Whether the item got equipped */
	public boolean equipped;
	/** Whether the item was equipped on the right hand */
	public boolean rightHand;
	/** Whether the item was equipped on the left hand */
	public boolean leftHand;

	/* If a field is added, update clear() */

	private static final InventoryEquipResult INSTANCE = new InventoryEquipResult();

	static InventoryEquipResult empty() {
		return get(false, false, false);
	}

	static InventoryEquipResult get(boolean equipped_, boolean rightHand_, boolean leftHand_) {
		INSTANCE.clear();
		if (equipped_) {
			INSTANCE.equipped = true;
			INSTANCE.rightHand = rightHand_;
			INSTANCE.leftHand = leftHand_;
		} else {
			assert !rightHand_;
			assert !leftHand_;
		}
		assert INSTANCE.equipped == equipped_;
		assert INSTANCE.rightHand == rightHand_;
		assert INSTANCE.leftHand == leftHand_;
		return INSTANCE;
	}

	private void clear() {
		this.equipped = false;
		this.rightHand = false;
		this.leftHand = false;
	}

	public /* @Nullable */ Hands toHands() {
		if (rightHand)
			return leftHand ? Hands.BOTH : Hands.RIGHT;
		else
			return leftHand ? Hands.LEFT : null;
	}

}
