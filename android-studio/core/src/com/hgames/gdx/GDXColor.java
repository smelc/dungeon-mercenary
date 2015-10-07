package com.hgames.gdx;

import com.badlogic.gdx.graphics.Color;
import com.hgames.shared.color.IColor;

/**
 * @author Clément Hurlin
 */
public class GDXColor extends Color implements IColor {

	/**
	 * @param r
	 *            The red component.
	 * @param g
	 *            The green component.
	 * @param b
	 *            The blue component.
	 * @param a
	 *            The alpha (transparency) component.
	 */
	public GDXColor(int r, int g, int b, int a) {
		super(r / 255f, g / 255f, b / 255f, a / 255f);
	}

	public GDXColor(float r, float g, float b, float a) {
		super(r, g, b, a);
	}

	public GDXColor(Color c) {
		this(c.r, c.g, c.b, c.a);
	}

	@Override
	public int getRed() {
		return Math.round(r * 255f);
	}

	@Override
	public int getGreen() {
		return Math.round(g * 255f);
	}

	@Override
	public int getBlue() {
		return Math.round(b * 255f);
	}

	@Override
	public int getAlpha() {
		return Math.round(a * 255f);
	}
}
