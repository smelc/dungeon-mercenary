package com.hgames.shared.item;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import squidpony.panel.IColoredString;

import com.hgames.shared.IColoredStringProvider;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;

/**
 * @author Clément Hurlin
 * 
 * @param <T>
 *            The type of colors.
 */
public class InventoryItemDisplay<T> implements IColoredStringProvider<T> {

	/** The corresponding item */
	public final Item item;

	/** The text to display */
	public final IColoredString<T> display;

	public InventoryItemDisplay(Item item, IColoredString<T> display) {
		this.display = display;
		this.item = item;
	}

	@Override
	public IColoredString<T> toColoredString() {
		return display;
	}

	/**
	 * @param cc
	 * @param in
	 * @return {@code in} transformed into {@code cc}'s color.
	 */
	public static <T extends IColor> List<InventoryItemDisplay<T>> transform(HColorCenter<T> cc,
			Collection<? extends InventoryItemDisplay<? extends IColor>> in) {
		final List<InventoryItemDisplay<T>> result = new ArrayList<InventoryItemDisplay<T>>(in.size());
		for (InventoryItemDisplay<? extends IColor> i : in)
			result.add(new InventoryItemDisplay<T>(i.item, cc.translate(i.display)));
		return result;
	}
}
