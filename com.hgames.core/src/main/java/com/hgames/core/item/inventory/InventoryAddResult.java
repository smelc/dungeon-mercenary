package com.hgames.core.item.inventory;

import com.hgames.core.item.Item;
import com.hgames.core.messages.IMessages.Hands;

/**
 * The return type of {@link IInventory#add(Item)}.
 * 
 * @author smelC
 * 
 * @see InventoryEquipResult
 */
public class InventoryAddResult {

	private boolean added;
	private boolean equipped;
	private boolean inRightHand;
	private boolean inLeftHand;

	private static final InventoryAddResult INSTANCE = new InventoryAddResult();

	static InventoryAddResult get(boolean added_, boolean equipped_, boolean inRightHand_, boolean inLeftHand_) {
		INSTANCE.clear();
		if (added_) {
			INSTANCE.added = added_;
			if (equipped_) {
				INSTANCE.equipped = equipped_;
				INSTANCE.inRightHand = inRightHand_;
				INSTANCE.inLeftHand = inLeftHand_;
			} else {
				assert !inRightHand_;
				assert !inLeftHand_;
			}
		} else {
			assert !equipped_;
			assert !inRightHand_;
			assert !inLeftHand_;
		}
		assert INSTANCE.added == added_;
		assert INSTANCE.equipped == equipped_;
		assert INSTANCE.inRightHand == inRightHand_;
		assert INSTANCE.inLeftHand == inLeftHand_;
		return INSTANCE;
	}

	static InventoryAddResult get(boolean added, InventoryEquipResult ier) {
		return get(added, ier.equipped, ier.leftHand, ier.rightHand);
	}

	public boolean added() {
		return added;
	}

	public boolean equipped() {
		return equipped;
	}

	public /* @Nullable */ Hands toHands() {
		if (inRightHand)
			return inLeftHand ? Hands.BOTH : Hands.RIGHT;
		else
			return inLeftHand ? Hands.LEFT : null;
	}

	private void clear() {
		added = false;
		equipped = false;
		inRightHand = false;
		inLeftHand = false;
	}

}
