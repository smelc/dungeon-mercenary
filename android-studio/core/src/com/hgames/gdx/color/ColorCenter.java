package com.hgames.gdx.color;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.hgames.shared.IGame.ColorFilterKind;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;

import squidpony.IFilter;
import squidpony.squidmath.RNG;

/**
 * A concrete implementation of {@link HColorCenter} for libgdx's {@link Color}.
 * 
 * @author smelC
 */
public class ColorCenter extends HColorCenter.Skeleton<Color> {

	public ColorCenter(RNG detail, IFilter<Color> filter) {
		super(detail, filter);
	}

	@Override
	protected Color create(int red, int green, int blue, int opacity) {
		final float r = red / 255f;
		final float g = green / 255f;
		final float b = blue / 255f;
		final float a = opacity / 255f;

		return filter == null ? new Color(r, g, b, a) : filter.alter(r, g, b, a);
	}

	@Override
	public Color add(Color t, float amount, boolean changeAlpha) {
		if (amount == 0)
			return t;
		else
			/* Color's constructor does clamping */
			return new Color(t.r + amount, t.g + amount, t.b + amount, changeAlpha ? t.a + amount : t.a);
	}

	@Override
	public Color set(Color base, com.hgames.shared.color.HColorCenter.Component c, float f) {
		switch (c) {
		case RED:
			return get(MathUtils.round(f * 255f), getGreen(base), getBlue(base), getAlpha(base));
		case GREEN:
			return get(getRed(base), MathUtils.round(f * 255f), getBlue(base), getAlpha(base));
		case BLUE:
			return get(getRed(base), getGreen(base), MathUtils.round(f * 255f), getAlpha(base));
		case ALPHA:
			return get(getRed(base), getGreen(base), getBlue(base), MathUtils.round(f * 255f));
		}
		throw Utils.newUnmatchedISE(c);
	}

	@Override
	public ColorCenter withFilter(IFilter<Color> f) {
		final ColorCenter result = new ColorCenter(detail, f);
		result.setLevelColors(levelColors);
		return result;
	}

	@Override
	public boolean hasFilter(ColorFilterKind cfk) {
		if (cfk == null)
			return filter == null;
		else {
			if (filter == null)
				return false;
			switch (cfk) {
			case MONOCHROMATIC:
				return filter instanceof squidpony.squidgrid.gui.gdx.Filters.GrayscaleFilter;
			}
			throw Utils.newUnmatchedISE(cfk);
		}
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
