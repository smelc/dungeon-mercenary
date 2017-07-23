package com.hgames.core.dm.item;

/**
 * @author smelC
 */
// FIXME MOVE ME in inventory package
public class InventoryEquipResult {

	/** Whether the item was equipped */
	public final boolean equipped;
	/** Whether the item was equipped on the right hand */
	public final boolean rightHand;
	/** Whether the item was equipped on the left hand */
	public final boolean leftHand;

	InventoryEquipResult(boolean equipped, boolean rightHand, boolean leftHand) {
		this.equipped = equipped;
		this.rightHand = rightHand;
		this.leftHand = leftHand;
	}

}
