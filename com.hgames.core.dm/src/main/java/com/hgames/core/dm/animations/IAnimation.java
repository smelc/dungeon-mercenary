package com.hgames.core.dm.animations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.IMapCellAffector;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.technique.IAOE;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public interface IAnimation {

	/** The level on which the animation takes place */
	public Level<?> getLevel();

	public AnimationKind getAnimationKind();

	/**
	 * @return The duration of this animation. Use 0 or a negative value to
	 *         request the default duration.
	 */
	public float getDuration();

	/**
	 * @return The {@link Runnable} to execute after this animation.
	 */
	public /* @Nullable */ Runnable getPost();

	public void setPost(Runnable r);

	/**
	 * @return If true, filter walls; if false not; if null only consider walls.
	 */
	public Boolean filterWalls();

	public boolean supportFilterWalls();

	public boolean isLockingInput();

	public boolean isIgnoringScheduling();

	/**
	 * @return Whether it could be honored. Only false for empty nary
	 *         animations.
	 */
	public boolean setLockInput();

	/**
	 * @return Whether it could be honored. Only false for empty nary
	 *         animations.
	 */
	public boolean setIgnoreScheduling();

	/**
	 * @return Whether it could be honored. Only false for empty nary
	 *         animations.
	 */
	public boolean setLockInputAndIgnoreScheduling();

	/**
	 * @author smelC
	 */
	public static enum AnimationKind {
		/** Kind corresponding to {@link IAnimation.Breath}. */
		BREATH,
		/** Kind corresponding to {@link IAnimation.Beam}. */
		BEAM,
		/** Kind corresponding to {@link IAnimation.Nine}. */
		NINE,
		/** Kind corresponding to {@link IAnimation.Nop}. */
		NOP,
		/** Kind corresponding to {@link IAnimation.Parallel}. */
		PARALLEL,
		/** Kind corresponding to {@link IAnimation.Sequence}. */
		SEQUENCE,
		/** Kind corresponding to {@link IAnimation.Slide}. */
		SLIDE,
		/** Kind corresponding to {@link IAnimation.Tint}. */
		TINT,
	}

	/**
	 * @author smelC
	 */
	public static abstract class Skeleton implements IAnimation {

		protected final Level<?> level;
		protected final AnimationKind kind;
		/* If true, filter walls; if false not; if null only consider walls */
		protected final Boolean filterWalls;
		protected Runnable post;

		/**
		 * @param level
		 *            The level where the animation takes place.
		 * @param kind
		 * @param filterWalls
		 *            If true, filter walls; if false not; if null only consider
		 *            walls
		 */
		public Skeleton(Level<?> level, AnimationKind kind, Boolean filterWalls) {
			this.level = level;
			this.kind = kind;
			this.filterWalls = filterWalls;
			this.post = null;
		}

		@Override
		public Level<?> getLevel() {
			return level;
		}

		@Override
		public final AnimationKind getAnimationKind() {
			return kind;
		}

		@Override
		public Boolean filterWalls() {
			return filterWalls;
		}

		@Override
		public final boolean supportFilterWalls() {
			switch (getAnimationKind()) {
			case BEAM:
			case BREATH:
			case NINE:
			case NOP:
			case SLIDE:
			case TINT:
				return true;
			case PARALLEL:
			case SEQUENCE:
				return false;
			}
			throw Utils.newUnmatchedISE(getAnimationKind());
		}

		@Override
		public Runnable getPost() {
			return post;
		}

		@Override
		public void setPost(Runnable r) {
			this.post = r;
		}

	}

	/**
	 * @author smelC
	 */
	class NAryAnimation extends Skeleton {

		protected final float duration;
		protected final List<? extends IAnimation> subs;

		protected NAryAnimation(Level<?> level, AnimationKind kind, float duration, Boolean filterWalls,
				List<? extends IAnimation> subs) {
			super(level, kind, filterWalls);
			this.duration = duration;
			this.subs = subs;
		}

		public final boolean isEmpty() {
			return subs.isEmpty();
		}

		@Override
		public final float getDuration() {
			return duration;
		}

		public final List<? extends IAnimation> getSubs() {
			return subs;
		}

		@Override
		public boolean isLockingInput() {
			final int sz = subs.size();
			for (int i = 0; i < sz; i++) {
				if (subs.get(i).isLockingInput())
					return true;
			}
			return false;
		}

		@Override
		public boolean isIgnoringScheduling() {
			final int sz = subs.size();
			for (int i = 0; i < sz; i++) {
				if (subs.get(i).isIgnoringScheduling())
					return true;
			}
			return false;
		}

		@Override
		public boolean setLockInput() {
			final int sz = subs.size();
			for (int i = 0; i < sz; i++) {
				if (subs.get(i).setLockInput())
					return true;
			}
			return false;
		}

		@Override
		public boolean setIgnoreScheduling() {
			final int sz = subs.size();
			for (int i = 0; i < sz; i++) {
				if (subs.get(i).setIgnoreScheduling())
					return true;
			}
			return false;
		}

		@Override
		public boolean setLockInputAndIgnoreScheduling() {
			final int sz = subs.size();
			for (int i = 0; i < sz; i++) {
				if (subs.get(i).setLockInputAndIgnoreScheduling())
					return true;
			}
			return false;
		}

	}

	/**
	 * @author smelC
	 */
	class AtomicAnimation extends Skeleton {

		public static final float DEFAULT_DURATION = 0.5f;

		private final float duration;
		private boolean isLockingInput = false;
		private boolean isIgnoringScheduling = false;

		/**
		 * @param level
		 * @param kind
		 * @param duration
		 *            Can be negative to indicate that a default value must be
		 *            used.
		 * @param filterWalls
		 */
		public AtomicAnimation(Level<?> level, AnimationKind kind, float duration, Boolean filterWalls) {
			super(level, kind, filterWalls);
			if (kind == AnimationKind.NOP)
				this.duration = duration;
			else
				this.duration = duration < 0f ? DEFAULT_DURATION : duration;
		}

		@Override
		public final float getDuration() {
			return duration;
		}

		@Override
		public boolean isLockingInput() {
			return isLockingInput;
		}

		@Override
		public boolean isIgnoringScheduling() {
			return isIgnoringScheduling;
		}

		@Override
		public final boolean setLockInput() {
			return setLockInput(true);
		}

		public final boolean setLockInput(boolean val) {
			this.isLockingInput = val;
			return true;
		}

		@Override
		public final boolean setIgnoreScheduling() {
			return setIgnoreScheduling(true);
		}

		public final boolean setIgnoreScheduling(boolean val) {
			this.isIgnoringScheduling = val;
			return true;
		}

		@Override
		public final boolean setLockInputAndIgnoreScheduling() {
			return setLockInputAndIgnoreScheduling(true);
		}

		public final boolean setLockInputAndIgnoreScheduling(boolean val) {
			boolean res = setLockInput(val);
			res &= setIgnoreScheduling(val);
			return res;
		}
	}

	/**
	 * An animation that does multiple animations in sequence.
	 * 
	 * @author smelC
	 */
	public static final class Sequence extends NAryAnimation {

		/**
		 * Use this constructor when you want to attach a postcondition to the
		 * sequence and don't want to erase the only animation's postcondition
		 * if the sequence would be of size 1.
		 * 
		 * @param level
		 * @param subs
		 */
		private Sequence(Level<?> level, List<? extends IAnimation> subs) {
			super(level, AnimationKind.SEQUENCE, computeDuration(subs), /* Irrelevant */ false, subs);
		}

		protected static float computeDuration(List<? extends IAnimation> subs) {
			final int nbs = subs.size();
			float result = 0f;
			for (int j = 0; j < nbs; j++) {
				final IAnimation sub = subs.get(j);
				result += sub.getDuration();
			}
			return result;
		}

		public static final float DEFAULT_NINE_SPARKS_DURATION = 0.15f;

		public static final float DEFAULT_NINE_CIRCLE_DURATION = 0.09f;

		@Override
		public String toString() {
			return "(" + com.hgames.lib.Strings.join(subs, "; ") + ")";
		}

		public static /* @Nullable */ IAnimation create(Level<?> level, /* @Nullable */ IAnimation first,
				/* @Nullable */ IAnimation second) {
			if (first == null)
				return second;
			if (second == null)
				return first;
			final List<IAnimation> list = new ArrayList<IAnimation>(2);
			list.add(first);
			list.add(second);
			return create(level, list);
		}

		public static IAnimation create(Level<?> level, IAnimation first, IAnimation second, IAnimation thd) {
			final List<IAnimation> list = new ArrayList<IAnimation>(2);
			if (first != null)
				/* Defense */
				list.add(first);
			if (second != null)
				/* Defense */
				list.add(second);
			if (thd != null)
				/* Defense */
				list.add(thd);
			return create(level, list);
		}

		/**
		 * @param level
		 * @param animations
		 *            All these animations must be in {@code level}.
		 */
		public static IAnimation create(Level<?> level, List<? extends IAnimation> animations) {
			switch (animations.size()) {
			case 0:
				return new Sequence(level, Collections.<IAnimation> emptyList());
			case 1:
				return animations.iterator().next();
			default:
				return new IAnimation.Sequence(level, animations);
			}
		}

		/**
		 * @param duration
		 * @return An animation that tints the center of nine cells, and
		 *         randomly tint members of the nine cells around this center.
		 */
		public static IAnimation createNineSparks(Level<?> level, float duration, Coord center, IColor tinter,
				RNG detail, int chance, boolean filterWalls) {
			final List<Tint> subs = new ArrayList<Tint>(10);

			/* No delay for the first one */
			subs.add(new Tint(level, 0f, center, tinter, filterWalls));
			for (Direction d : Direction.values()) {
				if (d == Direction.NONE)
					continue;
				if (detail.nextInt(chance) == 0) {
					final boolean neg = detail.nextBoolean();
					final int off = detail.nextInt(26);
					final int noise = (neg ? -1 : 1) * off;
					subs.add(new Tint(level, duration, center.translate(d),
							ImmutableIColor.whiteify(tinter, 50 + noise), filterWalls));
				}
			}
			assert subs.size() <= 10;
			return create(level, subs);
		}

		public static IAnimation createNineSparks(Level<?> level, Coord center, IColor tinter, RNG detail,
				int chance, boolean filterWalls) {
			return createNineSparks(level, DEFAULT_NINE_SPARKS_DURATION, center, tinter, detail, chance,
					filterWalls);
		}

		public static IAnimation createAllNineSparks(Level<?> level, Coord center, IColor tinter, RNG detail,
				boolean filterWalls) {
			return createNineSparks(level, DEFAULT_NINE_SPARKS_DURATION, center, tinter, detail, 1,
					filterWalls);
		}

		/**
		 * @param duration
		 *            Likely use {@link #DEFAULT_NINE_CIRCLE_DURATION}.
		 * @return An animation that tints nine cells in circle-like sequence.
		 */
		public static IAnimation createNineCircle(Level<?> level, float duration, Coord center, IColor tinter,
				boolean filterWalls) {
			final List<Tint> subs = new ArrayList<Tint>(10);

			Direction dir = null;
			while (true) {
				if (dir == null)
					/* First roll */
					dir = Direction.RIGHT;
				else {
					dir = dir.counterClockwise();
					if (dir == Direction.RIGHT)
						/* Done */
						break;
				}
				assert dir != null;
				subs.add(new Tint(level, duration, center.translate(dir), tinter, filterWalls));
			}
			assert subs.size() <= 9;
			return create(level, subs);
		}

		// FIXME CH Use this constructor more often
		public static IAnimation createNineCircle(IAnimate target, IColor tinter, boolean filterWalls) {
			return createNineCircle(target.getLevel(), DEFAULT_NINE_CIRCLE_DURATION, target.toCoord(), tinter,
					filterWalls);
		}

		/**
		 * @return An animation that tints nine cells in a circle-like sequence,
		 *         with the color moving from {@code start} to {@code end}.
		 */
		public static IAnimation createNineCircleGradient(Level<?> level, Coord center, IColor start,
				IColor end, boolean filterWalls) {
			final List<Tint> subs = new ArrayList<Tint>(10);

			final IColor[] tinters = ImmutableIColor.gradient(start, end, 9);

			Direction dir = null;
			int i = 0;
			while (true) {
				if (dir == null)
					/* First roll */
					dir = Direction.RIGHT;
				else {
					dir = dir.counterClockwise();
					if (dir == Direction.RIGHT)
						/* Done */
						break;
				}
				assert dir != null;
				subs.add(new Tint(level, 0.07f, center.translate(dir), tinters[i], filterWalls));
				i++;
			}
			assert subs.size() <= 9;
			return create(level, subs);
		}

		/**
		 * @param duration
		 * @param center
		 * @param detail
		 * @param tinters
		 * @return An animation that color all ten cells at {@code center},
		 *         using the given tinters.
		 */
		public static IAnimation createTenSparks(Level<?> level, float duration, Coord center, RNG detail,
				boolean filterWalls, IColor... tinters) {
			final List<Tint> subs = new ArrayList<Tint>(10);

			/* No delay for the first one */
			subs.add(new Tint(level, 0f, center, detail.getRandomElement(tinters), filterWalls));
			final Direction[] dirs = Direction.values();
			final Direction[] shuffle = new Direction[dirs.length];
			for (Direction d : detail.shuffle(dirs, shuffle))
				subs.add(new Tint(level, duration, center.translate(d), detail.getRandomElement(tinters),
						filterWalls));
			assert subs.size() <= 10;
			return create(level, subs);
		}

		public static IAnimation createTenSparks(Level<?> level, Coord center, RNG detail,
				boolean filterWalls, IColor... tinters) {
			return createTenSparks(level, DEFAULT_NINE_SPARKS_DURATION, center, detail, filterWalls, tinters);
		}
	}

	/**
	 * An animation that does multiple animations in sequence.
	 * 
	 * @author smelC
	 */
	public static final class Parallel extends NAryAnimation {

		protected Parallel(Level<?> level, List<? extends IAnimation> subs) {
			super(level, AnimationKind.PARALLEL, computeDuration(subs), /* Irrelevant */ false, subs);
		}

		protected static float computeDuration(List<? extends IAnimation> subs) {
			final int nbs = subs.size();
			float result = 0f;
			for (int j = 0; j < nbs; j++) {
				final IAnimation sub = subs.get(j);
				// Take max of current delay and this duration
				result = Math.max(result, sub.getDuration());
			}
			return result;
		}

		@Override
		public String toString() {
			return "(" + com.hgames.lib.Strings.join(subs, " || ") + ")";
		}

		public static IAnimation create(Level<?> level, IAnimation first, IAnimation second) {
			final List<IAnimation> list = new ArrayList<IAnimation>(2);
			if (first != null)
				/* Defense */
				list.add(first);
			if (second != null)
				/* Defense */
				list.add(second);
			return create(level, list);
		}

		/**
		 * @param level
		 * @param animations
		 *            All these animations must be in {@code level}.
		 */
		public static IAnimation create(Level<?> level, List<? extends IAnimation> animations) {
			switch (animations.size()) {
			case 0:
				return new Parallel(level, Collections.<IAnimation> emptyList());
			case 1:
				return animations.iterator().next();
			default:
				return new IAnimation.Parallel(level, animations);
			}
		}
	}

	/**
	 * @author smelC
	 */
	public static final class Tint extends AtomicAnimation {

		public final Coord target;
		public final IColor tint;

		/**
		 * @param duration
		 *            Can be negative to indicate that a default value must be
		 *            used.
		 * @param filterWalls
		 *            If true, filter walls; if false not; if null only consider
		 *            walls
		 */
		public Tint(Level<?> level, float duration, Coord target, IColor tint, Boolean filterWalls) {
			super(level, AnimationKind.TINT, duration, filterWalls);
			assert tint != null;
			this.target = target;
			this.tint = tint;
		}

		// FIXME CH Use this constructor more often
		public Tint(IAnimate target, IColor tint, Boolean filterWalls) {
			this(target.getLevel(), -1, target.toCoord(), tint, filterWalls);
		}

		/**
		 * @param level
		 * @param target
		 * @param tint
		 * @return A tint with a default duration.
		 */
		public static Tint create(Level<?> level, Coord target, IColor tint, boolean filterWalls) {
			return new Tint(level, -1f, target, tint, filterWalls);
		}

		@Override
		public String toString() {
			return "Tint at " + target;
		}
	}

	/**
	 * The animation of the runic of force. Only created if the monster wasn't
	 * killed by the initial blow.
	 * 
	 * @author smelC
	 */
	public static final class Beam extends AtomicAnimation {

		/** The starting position of the attacked monster */
		public final Coord start;

		/** The end-position that the attacked monster reaches. */
		public final Coord end;

		public final boolean filterPlayersFOV;

		public final IColor tinter;

		/**
		 * @param duration
		 *            Can be negative to indicate that a default value must be
		 *            used.
		 */
		public Beam(Level<?> level, float duration, Coord start, Coord end, boolean filterFOV, IColor tinter,
				boolean filterWalls) {
			super(level, AnimationKind.BEAM, duration, filterWalls);
			this.start = start;
			this.end = end;
			this.filterPlayersFOV = filterFOV;
			this.tinter = tinter;
		}

	}

	/**
	 * An animation that tints all nine cells around a center.
	 * 
	 * @author smelC
	 */
	public static final class Nine extends AtomicAnimation implements IAOE {

		public final Coord center;

		public final IColor tinter;

		/**
		 * @param level
		 *            The level where the animation takes place.
		 * @param duration
		 *            Can be negative to indicate that a default value must be
		 *            used.
		 * @param center
		 * @param tinter
		 */
		public Nine(Level<?> level, float duration, Coord center, IColor tinter, boolean filterWalls) {
			super(level, AnimationKind.NINE, duration, filterWalls);
			this.center = center;
			this.tinter = tinter;
		}

		@Override
		public List<CoordNDouble> effect() {
			final List<CoordNDouble> result = new ArrayList<CoordNDouble>(9);
			final float f = 1.0f;
			for (Direction d : Direction.values()) {
				if (d != Direction.NONE)
					result.add(new CoordNDouble(center.translate(d), f));
			}
			return result;
		}

	}

	/**
	 * An animation that does nothing, useful to carry a
	 * {@link #setPost(Runnable) runnable}.
	 * 
	 * @author smelC
	 */
	public static final class Nop extends AtomicAnimation {

		/**
		 * @param duration
		 *            Can be negative to indicate that a default value must be
		 *            used.
		 */
		public Nop(Level<?> level, float duration) {
			super(level, AnimationKind.NOP, duration, true);
		}

	}

	/**
	 * @author smelC
	 */
	public static final class Breath extends AtomicAnimation {

		public final Map<Integer, List<Coord>> distance2Cells;

		public final IColor color;

		public IMapCellAffector affector;

		/**
		 * @param level
		 * @param distance2Cells
		 *            A map from the distance of the caster, to the cells
		 *            affected by the breath, at this distance. The caller
		 *            should forget its reference.
		 */
		public Breath(Level<?> level, Map<Integer, List<Coord>> distance2Cells, IColor color,
				boolean filterWalls) {
			super(level, AnimationKind.BREATH, -1, filterWalls);
			this.distance2Cells = distance2Cells;
			this.color = color;
		}

	}

	/**
	 * @author smelC
	 */
	public static final class Slide extends AtomicAnimation {

		public final Coord start;
		public final char sym;
		public final IColor color;
		public final Coord end;

		/** Whether 'sym' create lights while moving */
		public final boolean createLight;

		/** What to do on cells slided on */
		public /* @Nullable */ IMapCellAffector affector;

		/**
		 * @param level
		 *            The level where the animation takes place.
		 * @param createLight
		 *            Whether the symbol creates light while moving
		 * @param duration
		 *            Can be negative to indicate that a default value must be
		 *            used.
		 */
		public Slide(Level<?> level, Coord start, char sym, IColor color, Coord end, boolean createLight,
				float duration) {
			super(level, AnimationKind.SLIDE, duration, false);
			this.start = start;
			this.sym = sym;
			this.color = color;
			this.end = end;
			this.createLight = createLight;
			setLockInputAndIgnoreScheduling(true);
		}

	}
}
