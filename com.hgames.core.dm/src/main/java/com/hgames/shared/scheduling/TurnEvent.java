package com.hgames.shared.scheduling;

import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IAnimate.Attributes;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.shared.scheduling.IEvent.Skeleton;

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
			int level = attrs.getLevel(TemporaryEffectKind.SLOWNESS);
			if (1 <= level) {
				if (1 < level) {
					Global.errLog(Tags.GAME,
							TemporaryEffectKind.SLOWNESS + " should not stack, but I'm seeing it " + level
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

}
