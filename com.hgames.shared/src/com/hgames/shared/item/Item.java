package com.hgames.shared.item;

import squidpony.panel.IColoredString;

import com.hgames.shared.Utils;
import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IColorProvider;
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
	 * @return The kind of {@code this}. Allows to safely cast {@code this}.
	 */
	public Kind getItemKind();

	/**
	 * The various kind of items.
	 * 
	 * @author Clément Hurlin
	 */
	public static enum Kind {
		ARMOR, WEAPON;
	}

	/**
	 * @author Clément Hurlin
	 */
	public static abstract class Skeleton implements Item {

		@Override
		public final IColorProvider.Kind getColorProviderKind() {
			return IColorProvider.Kind.ITEM;
		}

		@Override
		public final Object toIColorProvider() {
			return this;
		}

	}

	/**
	 * @author Clément Hurlin
	 */
	public static class Util {

		/**
		 * @param i
		 * @return The number of runics within {@code i} or {@code 0} if none or
		 *         if it makes no sense for {@code i}.
		 */
		public static int nbNonVanillaRunics(Item i) {
			switch (i.getItemKind()) {
			case WEAPON:
				return ((IWeapon) i).nbRunics();
			case ARMOR:
				return ((IArmor) i).nbRunics();
			}
			throw Utils.newUnmatchedISE(i.getItemKind());
		}

	}
}
