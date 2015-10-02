package com.hgames.shared.item;

import squidpony.panel.IColoredString;

/**
 * @author Clément Hurlin
 * 
 * @param <T>
 *            The type of colors.
 */
public class InventoryItemDisplay<T> {

	/** The corresponding item */
	public final Item item;

	/** The text to display */
	public final IColoredString<T> display;

	public InventoryItemDisplay(Item item, IColoredString<T> display) {
		this.display = display;
		this.item = item;
	}

}
