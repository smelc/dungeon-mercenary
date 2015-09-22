package com.hgames.shared.item;

import java.awt.Color;

/**
 * The interface of items.
 * 
 * @author Clément Hurlin
 */
public interface Item {

	/**
	 * @return The character representing this item.
	 */
	public char toDraw();

	/**
	 * @return The color with which to draw {@link #toDraw()}.
	 */
	public Color getColor();

	/**
	 * @return The kind of {@code this}. Allows to safely cast {@code this}.
	 */
	public Kind getKind();

	/**
	 * The various kind of items.
	 * 
	 * @author Clément Hurlin
	 */
	public static enum Kind {
		WEAPON;
	}
}
