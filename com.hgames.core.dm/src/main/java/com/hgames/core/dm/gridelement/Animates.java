package com.hgames.core.dm.gridelement;

import com.hgames.core.dm.Colors;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.effect.Effect;
import com.hgames.core.dm.effect.EffectKind;
import com.hgames.core.dm.effect.ManyColorsEffect;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.rhogue.game.IMessageService;

/**
 * Static methods about {@link IAnimate}.
 * 
 * @author smelC
 */
public class Animates {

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

}
