package com.hgames.shared.ui.color;

import com.hgames.shared.color.IColorCenter;

/**
 * @author Clément Hurlin
 */
public class AWTColor extends java.awt.Color implements com.hgames.shared.color.IColor {

	private static final long serialVersionUID = -4655379836634872971L;

	/**
	 * A fresh instance. Ideally, only {@link IColorCenter} cache should call
	 * this method.
	 * 
	 * @param r
	 * @param g
	 * @param b
	 */
	public AWTColor(int r, int g, int b) {
		super(r, g, b);
	}

	/**
	 * A fresh instance. Ideally, only {@link IColorCenter} cache should call
	 * this method.
	 * 
	 * @param r
	 * @param g
	 * @param b
	 * @param alpha
	 */
	public AWTColor(int r, int g, int b, int alpha) {
		super(r, g, b, alpha);
	}

	@Override
	public String toString() {
		final StringBuilder result = new StringBuilder(16);
		result.append("(");
		result.append(getRed());
		result.append(",");
		result.append(getGreen());
		result.append(",");
		result.append(getBlue());
		final int alpha = getAlpha();
		if (0 < alpha) {
			result.append(",");
			result.append(alpha);
		}
		result.append(")");
		return result.toString();
	}

}
