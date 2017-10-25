package com.hgames.core.scheduling;

import com.hgames.core.Global;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.Animates;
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
		final boolean slow = Animates.isSlowedDown(animate);
		final boolean haste = Animates.isHasted(animate);
		if (haste && slow)
			return result;
		if (haste) {
			final int finally_ = result / 2;
			if (Global.DEBUG)
				Global.infoLog(Tags.SCHEDULING, animate + " is hasted, delay is " + finally_);
			return finally_;
		} else if (slow) {
			final int finally_ = result * 2;
			if (Global.DEBUG)
				Global.infoLog(Tags.SCHEDULING, animate + " is slowed down, delay is " + finally_);
			return finally_;
		} else
			return result;
	}

	public IAnimate getAnimate() {
		return animate;
	}

}
