package com.hgames.shared.item;

import java.util.ArrayList;
import java.util.Collection;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.IColoredStringProvider;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;

import squidpony.panel.IColoredString;

/**
 * @author Clément Hurlin
 * 
 * @param <T>
 *            The type of colors.
 */
public class InventoryItemDisplay<T> implements IColoredStringProvider<T> {

	/** The corresponding item or {@code null} if none */
	public final Item item;

	/** The text to display */
	public final IColoredString<T> display;

	public InventoryItemDisplay(@Nullable Item item, IColoredString<T> display) {
		this.display = display;
		this.item = item;
	}

	/**
	 * @param s
	 * @return A variant of {@code this} where {@code s} has been appended.
	 */
	public InventoryItemDisplay<T> append(IColoredString<T> s) {
		if (s.length() == 0)
			return this;
		else {
			final IColoredString.Impl<T> buf = new IColoredString.Impl<T>();
			buf.append(display);
			buf.append(s);
			return new InventoryItemDisplay<T>(item, buf);
		}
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
	public static <T> ArrayList<InventoryItemDisplay<T>> transform(HColorCenter<T> cc,
			Collection<? extends InventoryItemDisplay<? extends IColor>> in) {
		final ArrayList<InventoryItemDisplay<T>> result = new ArrayList<InventoryItemDisplay<T>>(in.size());
		for (InventoryItemDisplay<? extends IColor> i : in)
			result.add(new InventoryItemDisplay<T>(i.item, cc.translate(i.display)));
		return result;
	}
}
