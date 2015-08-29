package com.hgames.shared.color;

import java.awt.Color;

/**
 * Facilities about colors.
 * 
 * @author Clément Hurlin
 */
public class Colors {

	/**
	 * @param c
	 * @param a
	 * @return A variant of {@code c} whose alpha has changed to {@code a}.
	 */
	public static Color setAlpha(Color c, int a) {
		return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
	}

	/**
	 * @param c
	 * @param a
	 * @return A variant of {@code c} whose alpha has been summed up with
	 *         {@code a}.
	 */
	public static Color addAlpha(Color c, int a) {
		return new Color(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha() + a);
	}

	// final int red = c.getRed();
	// final int green = c.getGreen();
	// final int blue = c.getBlue();
}
