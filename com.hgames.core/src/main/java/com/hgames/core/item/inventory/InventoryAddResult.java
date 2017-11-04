package com.hgames.core.item.inventory;

import com.hgames.core.item.Item;

/**
 * The return type of {@link IInventory#add(Item)}.
 * 
 * @author smelC
 */
public interface InventoryAddResult {

	public boolean added();

	public boolean equipped();

	public boolean rightHand();

	public boolean leftHand();

	/**
	 * @author smelC
	 */
	public class Impl implements InventoryAddResult {

		private final boolean added;
		private final boolean equipped;
		private final boolean inRightHand;
		private final boolean inLeftHand;

		public Impl(boolean added, boolean equipped, boolean inRightHand, boolean inLeftHand) {
			this.added = added;
			this.equipped = equipped;
			this.inRightHand = inRightHand;
			this.inLeftHand = inLeftHand;
		}

		@Override
		public boolean added() {
			return added;
		}

		@Override
		public boolean equipped() {
			return equipped;
		}

		@Override
		public boolean rightHand() {
			return inRightHand;
		}

		@Override
		public boolean leftHand() {
			return inLeftHand;
		}

	}

}
