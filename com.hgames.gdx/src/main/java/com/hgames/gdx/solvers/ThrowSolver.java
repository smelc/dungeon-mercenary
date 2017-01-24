package com.hgames.gdx.solvers;

import com.hgames.gdx.GDXGame;
import com.hgames.shared.Game;
import com.hgames.shared.MustRunnable;
import com.hgames.shared.animations.IAnimation;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.level.Level;
import com.hgames.shared.scheduling.IEvent;
import com.hgames.shared.scheduling.Scheduler;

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
			animation = new IAnimation.Slide(level, src, thrownChar, thrownStuffColor, dst, false,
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
				game.locked = false;
			}
		};
		animation.setPost(r);
		game.getAnimationsPerformer().enqueueAnimation(animation);
		gdxGame.locked |= true;
	}

	protected abstract IEvent buildEvent(Level<?> level);

}
