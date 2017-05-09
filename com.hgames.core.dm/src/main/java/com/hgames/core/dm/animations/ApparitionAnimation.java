package com.hgames.core.dm.animations;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.MustRunnable;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.scheduling.MonsterTurnEvent;
import com.hgames.core.dm.scheduling.Scheduler;
import com.hgames.lib.color.IColor;

import squidpony.squidgrid.Direction;

/**
 * Animation to add new monsters to a Level.
 * 
 * @author smelC
 */
public class ApparitionAnimation {

	/**
	 * @param level
	 * @param animates
	 *            The elements that should appear. {@link IAnimate#toCoord()}
	 *            gives the position where to appear.
	 * @param start
	 *            The starting color of the animation.
	 * @param end
	 *            The ending color of the animation.
	 */
	public static IAnimation create(final Game<?> game, Level<?> level, List<IAnimate> animates, IColor start,
			IColor end) {
		final int sz = animates.size();
		final List<IAnimation> subs = new ArrayList<IAnimation>(sz);
		for (int i = 0; i < sz; i++) {
			final IAnimate animate = animates.get(i);
			final IAnimation sub = IAnimation.Sequence.createNineCircleGradient(level,
					IAnimation.Sequence.DEFAULT_NINE_CIRCLE_DURATION, animate.toCoord(), start, end, false);
			sub.setPost(new ApparitionRunnable(game, level, animate));
			subs.add(sub);
		}
		final IAnimation lock = new SetInputLockingAnimation(game, level, 0f, true, false);
		final IAnimation main = IAnimation.Parallel.create(level, subs);
		final IAnimation unlock = new SetInputLockingAnimation(game, level, 0f, false, true);
		return IAnimation.Sequence.create(level, lock, main, unlock);
	}

	/**
	 * @author smelC
	 */
	public static class ApparitionRunnable extends MustRunnable {

		protected final Game<?> game;
		protected final Level<?> level;
		protected final IAnimate animate;

		public ApparitionRunnable(Game<?> game, Level<?> level, IAnimate animate) {
			this.game = game;
			this.level = level;
			this.animate = animate;
		}

		@Override
		protected void run0() {
			final boolean added = level.addAnimateElementAt(false, animate, animate.toCoord(),
					Direction.OUTWARDS, false);
			final boolean visible;
			if (added) {
				final Scheduler scheduler = game.getScheduler();
				assert !scheduler.isBeingScheduled(animate);
				scheduler.schedule(new MonsterTurnEvent<>(game, animate));
				// Requerying the Coord, in case it got changed by placement
				// (fallback)
				visible = Boolean.TRUE.equals(level.visibleByPlayersFOV(animate.toCoord()));
				if (visible)
					game.getMessageService().write(game.getMessages().aFooAppears(animate));
			} else {
				Global.errLog(Tags.ANIMATIONS, "Could not add " + animate + " to " + animate.toCoord());
				visible = false;
			}

			post(added, visible);
		}

		protected void post(boolean added, boolean visible) {
			/* Nothing done */
		}

	}
}
