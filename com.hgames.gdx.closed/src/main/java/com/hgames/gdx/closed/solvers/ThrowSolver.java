package com.hgames.gdx.closed.solvers;

import com.hgames.core.MustRunnable;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.core.scheduling.IEvent;
import com.hgames.core.scheduling.Scheduler;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * 
 * @param <T>
 *            The type of color
 */
abstract class ThrowSolver<I extends ILevelIdentifier, T> {

	private final Game<I, T> game;

	ThrowSolver(Game<I, T> game) {
		this.game = game;
	}

	void solve(final IAnimate thrower, Coord src, /* @Nullable */ StandaloneTileMachine tiles, char thrownChar,
			IColor thrownStuffColor, Coord dst) {
		final float slideDuration = 0.5f;
		final IAnimation animation;
		{
			final Level<?, ?> level = thrower.getLevel();
			if (level == null)
				/* Should not happen */
				return;
			animation = new IAnimation.Slide(level, src, tiles, thrownChar, thrownStuffColor, dst, false,
					slideDuration);
		}
		final Runnable r = new MustRunnable() {
			@Override
			public void run0() {
				@SuppressWarnings("unchecked")
				final Level<I, T> level = (Level<I, T>) thrower.getLevel();
				if (level != null) {
					final Scheduler scheduler = game.getScheduler();
					if (thrower.isPlayer()) {
						/*
						 * Required, because doThrow's caller doesn't do that, but we need to do it
						 * before giving control back to the player.
						 */
						scheduler.popAndReschedulePlayerTurn();
					}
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

	protected abstract IEvent buildEvent(Level<I, T> level);

}
