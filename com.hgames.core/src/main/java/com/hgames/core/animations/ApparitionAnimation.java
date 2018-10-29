package com.hgames.core.animations;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.MustRunnable;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.scheduling.MonsterTurnEvent;
import com.hgames.core.scheduling.Scheduler;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * Animation to add new monsters to a Level. It takes care of a lot of stuff,
 * for example:
 * 
 * <ul>
 * <li>Checking visibility</li>
 * <li>Affecting scheduling</li>
 * </ul>
 * 
 * @author smelC
 */
public class ApparitionAnimation {

	/**
	 * This methods checks player-visibility: it creates a nop instead of a tint if
	 * invisible.
	 * 
	 * @param level
	 * @param animate
	 *            The element that should appear. {@link IAnimate#toCoord()} gives
	 *            the position where to appear.
	 * @param tint
	 *            The tinting color of the animation.
	 * @param apparitionText
	 *            The text to display, or null to use a default one.
	 */
	public static <I extends ILevelIdentifier, T> IAnimation create(final Game<I, T> game, Level<I, T> level,
			IAnimate animate, IColor tint, /* @Nullable */ String apparitionText) {
		assert level.getMapCellAt(animate.toCoord()) != null : "Invalid animate position: " + animate.toCoord();
		final Coord where = animate.toCoord();
		final boolean visible = level.getFovService().visibleByPlayersFOV(where);
		final IAnimation main = visible ?
				IAnimation.Sequence.createHighlight(game, level, where, tint, Boolean.FALSE)
				: new IAnimation.Nop();
		main.setPost(new ApparitionRunnable<I, T>(game, level, animate, apparitionText));
		main.setLockInputAndIgnoreScheduling();
		return main;
	}

	/**
	 * This methods checks player-visibility: it creates nops instead of tints if
	 * invisible.
	 * 
	 * @param level
	 * @param animates
	 *            The elements that should appear. {@link IAnimate#toCoord()} gives
	 *            the position where to appear.
	 * @param tint
	 *            The tinting color of the animation.
	 * @param apparitionText
	 *            The text to display, or null to use a default one.
	 */
	public static <I extends ILevelIdentifier, T> IAnimation createAll(final Game<I, T> game, Level<I, T> level,
			List<IAnimate> animates, IColor tint,
			/* @Nullable */ String apparitionText) {
		final int sz = animates.size();
		final List<IAnimation> subs = new ArrayList<IAnimation>(sz);
		final ILevelFovService fov = level.getFovService();
		for (int i = 0; i < sz; i++) {
			final IAnimate animate = animates.get(i);
			final Coord where = animate.toCoord();
			final boolean visible = fov.visibleByPlayersFOV(where);
			final IAnimation sub = visible ? 
				IAnimation.Sequence.createHighlight(game, level, where, tint, Boolean.FALSE) :
				new IAnimation.Nop();
			/* i == 0: put apparitionText only once */
			sub.setPost(new ApparitionRunnable<I, T>(game, level, animate, i == 0 ? apparitionText : null));
			subs.add(sub);
		}
		final IAnimation main = IAnimation.Parallel.create(subs);
		main.setLockInputAndIgnoreScheduling();
		return main;
	}

	/**
	 * @param level
	 * @param animates
	 *            The elements that should appear. {@link IAnimate#toCoord()} gives
	 *            the position where to appear.
	 * @param start
	 *            The starting color of the animation.
	 * @param end
	 *            The ending color of the animation.
	 * @param apparitionText
	 *            The text to display, or null to use a default one.
	 */
	public static <I extends ILevelIdentifier, T> IAnimation createNineCircle(final Game<I, T> game, Level<I, T> level,
			List<IAnimate> animates,
			IColor start, IColor end, /* @Nullable */ String apparitionText) {
		final int sz = animates.size();
		final List<IAnimation> subs = new ArrayList<IAnimation>(sz);
		for (int i = 0; i < sz; i++) {
			final IAnimate animate = animates.get(i);
			final IAnimation sub = IAnimation.Sequence.createNineCircleGradient(level, animate.toCoord(), start, end,
					false);
			sub.setPost(new ApparitionRunnable<I, T>(game, level, animate, apparitionText));
			subs.add(sub);
		}
		final IAnimation main = IAnimation.Parallel.create(subs);
		main.setLockInputAndIgnoreScheduling();
		return main;
	}

	/**
	 * @author smelC
	 * @param <T>
	 *            The type of colors
	 */
	public static class ApparitionRunnable<I extends ILevelIdentifier, T> extends MustRunnable {

		protected final Game<I, T> game;
		protected final Level<I, T> level;
		protected final IAnimate animate;
		protected /* @Nullable */ String apparitionText;

		public ApparitionRunnable(Game<I, T> game, Level<I, T> level, IAnimate animate) {
			this(game, level, animate, null);
		}

		/**
		 * @param game
		 * @param level
		 * @param animate
		 * @param apparitionText
		 *            The text to write, or null to use a default one (a foo appears!)
		 */
		public ApparitionRunnable(Game<I, T> game, Level<I, T> level, IAnimate animate,
				/* @Nullable */ String apparitionText) {
			this.game = game;
			this.level = level;
			this.animate = animate;
			this.apparitionText = apparitionText;
		}

		@Override
		protected void run0() {
			final boolean added = level.getAddService().addAnimateElementAt(game, false, animate, animate.toCoord(),
					Direction.OUTWARDS, false) != null;
			final boolean visible;
			if (added) {
				assert animate.getLevel() == level;
				final Scheduler scheduler = game.getScheduler();
				assert !scheduler.isBeingScheduled(animate);
				scheduler.schedule(new MonsterTurnEvent<>(game, animate));
				// Requerying the Coord, in case it got changed by placement
				// (fallback)
				visible = level.getFovService().visibleByPlayersFOV(animate.toCoord());
				if (visible) {
					game.getMessageService()
							.write(apparitionText == null ? game.getMessages().aFooAppears(animate) : apparitionText);
				}
			} else {
				Global.infoLog(Tags.ANIMATIONS, "Could not invoke " + animate + " at " + animate.toCoord());
				visible = false;
			}

			game.putAllOnScreen();

			post(added, visible);
		}

		@SuppressWarnings("unused")
		protected void post(boolean added, boolean visible) {
			/* Nothing done */
		}

		@Override
		public String toString() {
			return "ApparitionRunnable";
		}

	}
}
