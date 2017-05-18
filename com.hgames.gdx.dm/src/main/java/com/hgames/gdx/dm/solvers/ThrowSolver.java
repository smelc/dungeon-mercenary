package com.hgames.gdx.dm.solvers;

import com.hgames.core.dm.MustRunnable;
import com.hgames.core.dm.animations.IAnimation;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.scheduling.IEvent;
import com.hgames.core.dm.scheduling.Scheduler;
import com.hgames.lib.color.IColor;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * 
 * @param <U>
 *            The type of color
 */
abstract class ThrowSolver<U> {

	private final Game<U> game;

	ThrowSolver(Game<U> game) {
		this.game = game;
	}

	void solve(final IAnimate thrower, Coord src, char thrownChar, IColor thrownStuffColor, Coord dst) {
		final float slideDuration = 0.5f;
		final IAnimation animation;
		{
			final Level<?> level = thrower.getLevel();
			if (level == null)
				/* Should not happen */
				return;
			animation = new IAnimation.FixedDestSlide(level, src, thrownChar, thrownStuffColor, dst, false,
					slideDuration);
		}
		final Runnable r = new MustRunnable() {
			@Override
			public void run0() {
				final Level<?> level = thrower.getLevel();
				if (level != null) {
					final Scheduler scheduler = game.getScheduler();
					/*
					 * Required, because doThrow's caller doesn't do that, but
					 * we need to do it before giving control back to the
					 * player.
					 */
					scheduler.popAndReschedulePlayerTurn();
					final IEvent event = buildEvent(level);
					if (event != null)
						/* Execute event now! */
						scheduler.execute(event);
				}
			}
		};
		animation.setPost(r);
		final boolean set = animation.setLockInputAndIgnoreScheduling();
		assert set;
		game.getAnimationsPerformer().enqueueAnimation(animation);
	}

	protected abstract IEvent buildEvent(Level<?> level);

}
