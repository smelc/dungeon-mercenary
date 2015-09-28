package com.hgames.shared.item;

/**
 * @author Clément Hurlin
 */
public class InventoryItemDisplay {

	/** The corresponding item */
	public final Item item;

	/** The text to display */
	public final String display;

	public InventoryItemDisplay(Item item, String display) {
		this.display = display;
		this.item = item;
	}

}
