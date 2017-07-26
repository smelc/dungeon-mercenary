package com.hgames.core.gridelement;

import java.util.Collection;

import com.hgames.core.Colors;
import com.hgames.core.Global;
import com.hgames.core.Tags;
import com.hgames.core.Utils;
import com.hgames.core.effect.Effect;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.effect.ManyColorsEffect;
import com.hgames.core.messages.IMessages;
import com.hgames.core.mutprimitive.MutableInt;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
import com.hgames.rhogue.game.IMessageService;

import squidpony.squidmath.RNG;

/**
 * Static methods about {@link IAnimate}.
 * 
 * @author smelC
 */
public class Animates {

	public static/* @Nullable */IColor getLightUnderFow(IAnimate ae) {
		if (ae.isPlayer())
			/* For the player, such lights are displayed above the fow */
			return null;
		else {
			final Attributes attrs = ae.getAttributes();
			final IColor paralysisLight = EffectKind.PARALYSIS.toColor(attrs.getParalysisLevel());
			final IColor poisonLight = EffectKind.POISON.toColor(attrs.getPoisoningLevel());
			return ImmutableIColor.mean(paralysisLight, poisonLight);
		}
	}

	/**
	 * @param animate
	 * @return The index of the color of {@code animate} if it has
	 *         {@link EffectKind#MANY_COLORS} (valid in
	 *         {@link Colors#MANY_COLORS}). Otherwise something negative.
	 */
	public static int getManyColor(IAnimate animate) {
		final Attributes attrs = animate.getAttributes();
		if (attrs == null)
			return -1;
		final Effect effect = attrs.getTemporaryEffect(EffectKind.MANY_COLORS);
		if (effect == null || effect.shouldBeRemoved())
			return -1;
		if (!(effect instanceof ManyColorsEffect)) {
			assert false;
			Utils.logUnexpectedType(Tags.GAME, effect, ManyColorsEffect.class);
			return -1;
		}
		return ((ManyColorsEffect) effect).getCurrentColor();
	}

	public static int getFuryLevel(IAnimate ae) {
		final Attributes attrs = ae.getAttributes();
		if (attrs == null || attrs.effects == null)
			return 0;
		else
			return attrs.getFuryLevel();
	}

	public static boolean isHidden(IAnimate ae) {
		return !ae.getAttributes().discovered;
	}

	public static boolean isOfManyColors(IAnimate ae) {
		final Attributes attrs = ae.getAttributes();
		if (attrs == null)
			return false;
		if (attrs.hasEffect(EffectKind.MANY_COLORS))
			return true;
		return false;
	}

	public static boolean isParalyzed(IAnimate ae) {
		final Attributes attrs = ae.getAttributes();
		if (attrs == null || attrs.effects == null)
			return false;
		else
			return attrs.isParalyzed();
	}

	public static boolean allLiving(Collection<? extends IAnimate> aes) {
		for (IAnimate ae : aes) {
			if (ae.isDead()) {
				Global.errLog(Tags.GAME, ae + " is unexpectedly dead");
				return false;
			}
		}
		return true;
	}

	/**
	 * @param ms
	 * @param animate
	 * @param manyColorsContribution
	 */
	public static void applyManyColorsDrain(IMessageService ms, IMessages msgs, IAnimate animate,
			int manyColorsContribution) {
		if (manyColorsContribution <= 0)
			return;
		final int health = animate.getHealth();
		if (health <= 1)
			/* Cannot drain */
			return;
		final int lifeDrained = Math.min(health - 1, manyColorsContribution);
		final int resultingHealth = health - lifeDrained;
		animate.setHealth(resultingHealth);
		ms.write(msgs.youFeelThatTheMagnificientColorAuraAroundYouDrainSomeOfYourLife());
	}

	private static final MutableInt MANY_COLORS_CONTRIB = MutableInt.create(0);

	/**
	 * @param ae
	 * @return {@code true} if something changed.
	 */
	public static boolean tickTurn(IMessageService ms, IMessages msgs, IAnimate ae, RNG detail) {
		boolean change = false;
		/*
		 * Despite the apparences, MANY_COLORS_CONTRIB is used only once,
		 * because first call can only do something in players (whose spells are
		 * in the inventory) and the second call can only do something in
		 * monsters (whose spells are in Attributes).
		 */
		Animates.MANY_COLORS_CONTRIB.i = 0;
		change |= ae.getInventory().tickTurn(Animates.getManyColor(ae),
				ae.isPlayer() ? Animates.MANY_COLORS_CONTRIB : null);
		final Attributes attrs = ae.getAttributes();
		if (attrs != null) {
			final int damages = attrs.getPoisoningDuration();
			final boolean wounded;
			if (0 < damages) {
				/*
				 * true: protection protects against poisoning. Why ? Because
				 * it's good for the gameplay (it'll save your life if you think
				 * about it).
				 */
				ae.dealDamage(damages, true);
				if (Global.DEBUG) {
					Global.infoLog(Tags.COMBAT, (ae.isPlayer() ? "You" : "The " + ae.getMonsterKind())
							+ " suffers " + String.valueOf(damages) + " poison damage");
				}

				wounded = true;
			} else
				wounded = false;
			change |= wounded;
			change |= attrs.tickTurn(detail, ae.isPlayer() ? null : Animates.MANY_COLORS_CONTRIB);
		}
		Animates.applyManyColorsDrain(ms, msgs, ae, Animates.MANY_COLORS_CONTRIB.i);
		assert Animates.MANY_COLORS_CONTRIB.i == 0 || change;
		Animates.MANY_COLORS_CONTRIB.i = 0;
		final int regen = ae.getMonsterKind().getRegeneration();
		if (0 < regen) {
			final int fh = ae.getFullHealth();
			final int h = ae.getHealth();
			if (h < fh)
				ae.setHealth(Math.min(fh, h + regen));
		}
		return change;
	}

}
