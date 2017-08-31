package com.hgames.core.scheduling;

import com.hgames.core.Global;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.scheduling.IEvent.Skeleton;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 * @param <T>
 */
abstract class TurnEvent<T> extends Skeleton<T> {

	protected final IAnimate animate;

	private static final long serialVersionUID = 757584888739252489L;

	protected TurnEvent(Game<T> game, IAnimate animate) {
		super(game);
		this.animate = animate;
	}

	@Override
	public final int getDelay() {
		int result = animate.getDelay();
		final Attributes attrs = animate.getAttributes();
		if (attrs != null) {
			int level = attrs.getLevel(EffectKind.SLOWNESS);
			if (1 <= level) {
				if (1 < level) {
					Global.errLog(Tags.GAME,
							EffectKind.SLOWNESS + " should not stack, but I'm seeing it " + level
									+ " on " + animate + ". Correcting that.");
					/* Correct */
					level = 1;
				}
				/* Do it */
				result = result * (1 + level);
				if (Global.DEBUG)
					Global.infoLog(Tags.GAME, "Looks like " + animate + " is being slowed down");
			}
		}
		return result;
	}

	public IAnimate getAnimate() {
		return animate;
	}

}
