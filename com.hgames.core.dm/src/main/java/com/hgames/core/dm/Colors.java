package com.hgames.core.dm;

import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;

import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public class Colors {

	public static final IColor MESSAGES_REDISH = new ImmutableIColor(207, 56, 56);
	public static final IColor MUD_GOLEM = new ImmutableIColor(101, 56, 56);
	public static final IColor YOUNG_VAMPIRE = new ImmutableIColor(94, 155, 255);

	/* Potions */
	public static final IColor LIFE = new ImmutableIColor(22, 205, 0);
	public static final IColor HEALTH = new ImmutableIColor(255, 0, 0);
	public static final IColor TELEPATHY = new ImmutableIColor(25, 75, 215);
	public static final IColor FURY = new ImmutableIColor(94, 0, 73);
	public static final IColor NEGATION = new ImmutableIColor(25, 75, 215);
	public static final IColor STONE_HEART = new ImmutableIColor(137, 137, 137);

	public static final IColor STONE_HEART_DARKER = ImmutableIColor.newUniformOpaque(67);

	public static IColor vary(RNG rng, IColor color, int max, boolean varyAlpha) {
		final int maxpp = max + 1;
		final int red = com.hgames.lib.color.Colors
				.clampComponent(color.getRed() + ((rng.nextBoolean() ? 1 : -1) * rng.nextInt(maxpp)));
		final int green = com.hgames.lib.color.Colors
				.clampComponent(color.getGreen() + ((rng.nextBoolean() ? 1 : -1) * rng.nextInt(maxpp)));
		final int blue = com.hgames.lib.color.Colors
				.clampComponent(color.getBlue() + ((rng.nextBoolean() ? 1 : -1) * rng.nextInt(maxpp)));
		final int alpha;
		if (varyAlpha)
			alpha = com.hgames.lib.color.Colors
					.clampComponent(color.getAlpha() + ((rng.nextBoolean() ? 1 : -1) * rng.nextInt(maxpp)));
		else
			alpha = color.getAlpha();
		return new ImmutableIColor(red, green, blue, alpha);
	}

}
