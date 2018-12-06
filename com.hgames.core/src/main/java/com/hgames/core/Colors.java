package com.hgames.core;

import java.util.ArrayList;
import java.util.List;

import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class Colors {
	public static final IColor BURNT = ImmutableIColor.newUniformOpaque(96);
	public static final IColor CHASM_FG = ImmutableIColor.newUniformOpaque(51);
	public static final IColor CHASM_BG = ImmutableIColor.newUniformOpaque(14);
	/**
	 * A redish color. It is used, among other things for all +X runics levels and
	 * foo% (percents).
	 */
	public static final IColor DESCRIPTION_DAMAGE = new ImmutableIColor(252, 38, 35);
	/** A redish color */
	public static final IColor DESCRIPTION_NEGATIVE = DESCRIPTION_DAMAGE;
	/** Some greenish color. */
	public static final IColor DESCRIPTION_POSITIVE = new ImmutableIColor(40, 198, 26);
	/** Some blueish color */
	public static final IColor DESCRIPTION_DURATION = new ImmutableIColor(65, 84, 248);
	/**
	 * Used when displaying an armor amount.
	 */
	public static final IColor DESCRIPTION_PROTECTION = DESCRIPTION_DURATION;
	public static final IColor HANDS_BOTH = ImmutableIColor.newOpaque(244, 120, 38);
	public static final IColor HEALTH = new ImmutableIColor(255, 0, 0);
	public static final IColor FORCE = new ImmutableIColor(248, 144, 131);
	public static final IColor FORCE_DARKER = new ImmutableIColor(160, 81, 71);
	public static final IColor FURY = new ImmutableIColor(94, 0, 73);
	public static final IColor FURY_OVERLAY_1 = ImmutableIColor.setAlpha(FURY, 50);
	public static final IColor FURY_OVERLAY_2 = ImmutableIColor.setAlpha(FURY, 75);
	public static final IColor FURY_OVERLAY_3 = ImmutableIColor.setAlpha(FURY, 100);
	public static final IColor FURY_LIGHTER = new ImmutableIColor(176, 0, 137);
	public static final IColor FURY_LOT_LIGHTER = new ImmutableIColor(255, 34, 206);
	public static final IColor TOTEM_FURY = new ImmutableIColor(163, 0, 127);
	public static final IColor HASTE = new ImmutableIColor(255, 34, 34);
	public static final IColor HATCHING_LAYING_EGG_LEFT = ImmutableIColor.newOpaque(54, 202, 55);
	public static final IColor HATCHING_LAYING_EGG_RIGHT = ImmutableIColor.newOpaque(47, 108, 47);
	public static final IColor LIFE = new ImmutableIColor(22, 205, 0);
	/** A redish color */
	public static final IColor MAGIC_DRAIN = ImmutableIColor.newOpaque(255, 32, 32);
	public static final IColor[] MANY_COLORS;
	public static final IColor MANY_COLORS_RIGHT = ImmutableIColor.newOpaque(204, 204, 204);
	public static final IColor MESSAGES_REDISH = new ImmutableIColor(207, 56, 56);
	public static final IColor MUD_GOLEM = new ImmutableIColor(101, 56, 56);
	public static final IColor NEGATION = new ImmutableIColor(25, 75, 215);
	// public static final IColor PEDESTAL = new ImmutableIColor(219, 0, 126);
	// public static final IColor PEDESTAL = new ImmutableIColor(221, 96, 168);
	public static final IColor PARALYSIS_MONSTER_TEXT = ImmutableIColor.newOpaque(255, 187, 218);
	public static final IColor PEDESTAL = new ImmutableIColor(148, 18, 93);
	public static final IColor POISON = new ImmutableIColor(26, 140, 0);
	public static final IColor POISON_FG = new ImmutableIColor(63, 217, 0);
	public static final IColor POISON_OVERLAY_1 = ImmutableIColor.setAlpha(POISON, 50);
	public static final IColor POISON_OVERLAY_2 = ImmutableIColor.setAlpha(POISON, 75);
	public static final IColor POISON_OVERLAY_3 = ImmutableIColor.setAlpha(POISON, 100);
	public static final IColor PROTECTION = new ImmutableIColor(255, 168, 0);
	public static final IColor REGENERATION = LIFE;
	public static final IColor SHOOTER = PROTECTION;
	public static final IColor SLOWNESS = new ImmutableIColor(255, 153, 200);
	public static final IColor SLOWNESS_LEFT = new ImmutableIColor(255, 153, 200);
	public static final IColor SLOWNESS_RIGHT = new ImmutableIColor(145, 56, 108);
	public static final IColor SPECIAL_ATTACK_LEFT = new ImmutableIColor(161, 61, 61);
	public static final IColor SPECIAL_ATTACK_RIGHT = new ImmutableIColor(60, 16, 16);
	public static final IColor STONE_HEART = new ImmutableIColor(137, 137, 137);
	public static final IColor STONE_HEART_DARKER = ImmutableIColor.newUniformOpaque(67);
	public static final IColor TELEPATHY = new ImmutableIColor(25, 75, 215);
	public static final IColor TELEPATHY_LEFT = new ImmutableIColor(40, 86, 219);
	public static final IColor TELEPATHY_RIGHT = new ImmutableIColor(20, 45, 116);
	public static final IColor TELEPORTATION = new ImmutableIColor(0, 180, 255);
	public static final IColor TOMBS = ImmutableIColor.newUniformOpaque(65);
	public static final IColor TORCHES = new ImmutableIColor(255, 0, 0);
	public static final IColor TOUGHNESS = new ImmutableIColor(255, 93, 0);
	public static final IColor TOTEM_TOUGHNESS = TOUGHNESS;
	public static final IColor WET = new ImmutableIColor(0, 0, 255);
	public static final IColor WIELDED = new ImmutableIColor(150, 150, 150);
	public static final IColor YOUNG_VAMPIRE = new ImmutableIColor(94, 155, 255);

	static {
		/*
		 * The number of colors must be bounded (instead of generating a fresh totally
		 * random one on demand), to avoid filling IColorCenter's cache.
		 */
		final List<IColor> manyColors = new ArrayList<IColor>();
		manyColors.add(com.hgames.lib.color.Colors.WHITE);
		manyColors.add(ImmutableIColor.newOpaque(255, 147, 58));
		manyColors.add(ImmutableIColor.newOpaque(91, 210, 0));
		manyColors.add(ImmutableIColor.newOpaque(230, 18, 36));
		manyColors.add(ImmutableIColor.newOpaque(230, 18, 170));
		manyColors.add(ImmutableIColor.newOpaque(18, 41, 230));
		manyColors.add(ImmutableIColor.newOpaque(76, 79, 111));
		manyColors.add(ImmutableIColor.newOpaque(242, 234, 10));
		manyColors.add(ImmutableIColor.newOpaque(111, 92, 64));
		/* We rely on this for an animation */
		assert 9 <= manyColors.size();
		MANY_COLORS = manyColors.toArray(new IColor[manyColors.size()]);
	}

	public static IColor vary(IRNG rng, IColor color, int max, boolean varyAlpha) {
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
