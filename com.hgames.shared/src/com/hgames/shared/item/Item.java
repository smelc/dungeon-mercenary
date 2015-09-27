package com.hgames.shared.item;

import com.hgames.shared.IColorProvider;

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
