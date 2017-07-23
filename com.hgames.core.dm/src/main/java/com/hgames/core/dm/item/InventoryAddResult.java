package com.hgames.core.dm.item;

/**
 * The return type of {@link Inventory#add(Item)}.
 * 
 * @author smelC
 */
// FIXME MOVE ME in inventory package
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
