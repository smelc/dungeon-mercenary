package com.hgames.shared.item;

import squidpony.panel.IColoredString;

import com.hgames.shared.IColorProvider;
import com.hgames.shared.color.IColor;
import com.hgames.shared.messages.IMessages;

/**
 * The interface of items.
 * 
 * @author Clément Hurlin
 */
public interface Item extends IColorProvider {

	/**
	 * @return The character representing this item.
	 */
	public char toDraw();

	/**
	 * @param msg
	 * @param expandRunics
	 * @return The text to display to the user for this item (for example in the
	 *         inventory).
	 */
	public IColoredString<IColor> present(IMessages msg, boolean expandRunics);

	/**
	 * @return The number of runics on this weapon. Does not count the vanilla
	 *         runic.
	 */
	public int nbRunics();

	/**
	 * @return The kind of {@code this}. Allows to safely cast {@code this}.
	 */
	public Kind getItemKind();

	/**
	 * The various kind of items.
	 * 
	 * @author Clément Hurlin
	 */
	public static enum Kind {
		WEAPON;
	}

	/**
	 * @author Clément Hurlin
	 */
	public static abstract class Skeleton implements Item {

		@Override
		public IColorProvider.Kind getColorProviderKind() {
			return IColorProvider.Kind.ITEM;
		}

	}
}
