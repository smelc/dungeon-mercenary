package com.hgames.gdx.dm.solvers;

import com.hgames.core.dm.MustRunnable;
import com.hgames.core.dm.animations.IAnimation;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.scheduling.IEvent;
import com.hgames.core.dm.scheduling.Scheduler;
import com.hgames.gdx.dm.GDXGame;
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
		final GDXGame gdxGame = (GDXGame) game;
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
						scheduler.execute(event);
				}
				// else should not happen
				/*
				 * This executes the event (as well as the events created by the
				 * event), as well as ticking the player's turn.
				 */
				game.playUntilPlayerTurn(thrower);
				/* When we leave, it's the player's turn, as expected */
				game.getInputService().considerInput();
			}
		};
		animation.setPost(r);
		game.getAnimationsPerformer().enqueueAnimation(animation);
		gdxGame.getInputService().ignoreInput();
	}

	protected abstract IEvent buildEvent(Level<?> level);

}
