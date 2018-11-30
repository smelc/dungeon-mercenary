package com.hgames.gdx.closed.color;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.IGame.ColorFilterKind;
import com.hgames.core.level.colors.ILevelColors;
import com.hgames.gdx.GDXUtils;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;

import squidpony.IFilter;
import squidpony.squidmath.IRNG;

/**
 * A concrete implementation of {@link HColorCenter} for libgdx's {@link Color}.
 * 
 * @author smelC
 */
public final class ColorCenter extends HColorCenter.Skeleton<Color> {

	/** The level colors to restore when a filter is removed. Can be null. */
	protected final ILevelColors<Color> initial;

	public ColorCenter(IRNG detail, IFilter<Color> filter) {
		this(detail, filter, null);
	}

	private ColorCenter(IRNG detail, IFilter<Color> filter, ILevelColors<Color> initial) {
		super(detail, filter);
		this.initial = initial;
	}

	@Override
	protected Color create(int red, int green, int blue, int opacity) {
		return filter == null ? GDXUtils.newColor(red, green, blue, opacity)
				: /* to gdx's floats */ filter.alter(red / 255f, green / 255f, blue / 255f, opacity / 255f);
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
	public Color cpy(Color t) {
		return t.cpy();
	}

	@Override
	public Color set(Color base, com.hgames.core.color.HColorCenter.Component c, float f) {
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
	public ColorCenter withFilter(final IFilter<Color> f) {
		/*
		 * We need to throw away 'this', because it contains precompiled instances of T
		 * (see most final fields about items and monsters in the super class).
		 */
		if (f == null) {
			final ColorCenter result = new ColorCenter(detail, f);
			result.setLevelColors(initial == null ? levelColors : initial);
			return result;
		} else {
			/* 'result' is a ColorCenter with #initial set */
			final ColorCenter result = new ColorCenter(detail, f, initial == null ? levelColors : initial);
			final ILevelColors.EndoFilter<Color> endof = new ILevelColors.EndoFilter<Color>() {
				@Override
				public Color alter(Color t) {
					return new Color(f.alter(t.r, t.g, t.b, t.a));
				}
			};
			/* We need to do that, because ILevelColors is precompiled to T */
			/*
			 * Here we take 'save', in case multiple filters are applied in a row. We always
			 * want to apply the filter on the initial ILevelColors.
			 */
			result.setLevelColors((initial == null ? levelColors : initial).applyFilter(endof));
			return result;
		}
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
				return filter instanceof squidpony.squidgrid.gui.gdx.GrayscaleFilter;
			}
			throw Utils.newUnmatchedISE(cfk);
		}
	}

	@Override
	public IColor unsafeToIColor(Object o) {
		if (o instanceof IColor)
			return (IColor) o;
		else if (o instanceof Color)
			return toIColor((Color) o);
		else {
			Global.errLog(Tags.RENDER, "Cannot convert instance of "
					+ (o == null ? "null" : o.getClass().getSimpleName()) + " to " + IColor.class.getSimpleName());
			return Colors.WHITE;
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

	@Override
	public float get(IColor color, Component c) {
		switch (c) {
		case ALPHA:
			return color.getAlpha() / 255f;
		case BLUE:
			return color.getBlue() / 255f;
		case GREEN:
			return color.getGreen() / 255f;
		case RED:
			return color.getRed() / 255f;
		}
		throw Exceptions.newUnmatchedISE(c);
	}

	@Override
	public void pourInto(IColor color, Color mutated) {
		mutated.r = color.getRed() / 255f;
		mutated.g = color.getGreen() / 255f;
		mutated.b = color.getBlue() / 255f;
		mutated.a = color.getAlpha() / 255f;
	}
}
