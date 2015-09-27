package com.hgames.shared.ui.color;

import java.awt.Color;

/**
 * Facilities about colors.
 * 
 * @author Clément Hurlin
 */
public class Colors {

	/**
	 * @param c
	 * @param i
	 * @return Add {@code i} to all components of {@code c}. The resulting color
	 *         MUST be valid.
	 * @throws IllegalArgumentException
	 *             If a component of the result would exceed 255.
	 */
	public static Color addAll(Color c, int i) {
		return new Color(c.getRed() + i, c.getGreen() + i, c.getBlue() + i);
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

	/**
	 * @param c
	 * @param a
	 * @return A variant of {@code c} whose alpha has changed to {@code a}.
	 */
	public static Color setAlpha(Color c, int a) {
		return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
	}

	/**
	 * @param color
	 * @param i
	 * @return {@code color} made closer to black by at most {@code i}.
	 */
	public static Color blackify(Color color, int i) {
		if (color == null)
			return null;
		else {
			int decrease = i;
			decrease = Math.min(i, color.getRed());
			decrease = Math.min(i, color.getBlue());
			decrease = Math.min(i, color.getGreen());
			return addAll(color, -decrease);
		}
	}

	/**
	 * @param i
	 * @return {@code new Color(i, i, i)}.
	 */
	public static Color newUniform(int i) {
		return new Color(i, i, i);
	}
}
