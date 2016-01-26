package com.hgames.gdx.color;

import com.badlogic.gdx.graphics.Color;
import com.hgames.shared.color.HColorCenter;

import squidpony.squidmath.RNG;

/**
 * A concrete implementation of {@link HColorCenter} for libgdx's {@link Color}.
 * 
 * @author smelC
 */
public class ColorCenter extends HColorCenter.Skeleton<Color> {

	public ColorCenter(RNG detail) {
		super(detail);
	}

	@Override
	protected Color create(int red, int green, int blue, int opacity) {
		return new Color(red / 255f, green / 255f, blue / 255f, opacity / 255f);
	}

	@Override
	public Color getNoisy(Color t, float noise, boolean changeAlpha) {
		if (noise == 0)
			return t;
		else
			/* Color's constructor does clamping */
			return new Color(t.r + noise, t.g + noise, t.b + noise, changeAlpha ? t.a + noise : t.a);
	}

	@Override
	public int getRed(Color c) {
		return Math.round(c.r * 255f);
	}

	@Override
	public int getGreen(Color c) {
		return Math.round(c.g * 255f);
	}

	@Override
	public int getBlue(Color c) {
		return Math.round(c.b * 255f);
	}

	@Override
	public int getAlpha(Color c) {
		return Math.round(c.a * 255f);
	}

}
