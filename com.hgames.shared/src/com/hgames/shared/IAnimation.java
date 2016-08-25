package com.hgames.shared;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.level.Level;
import com.hgames.shared.technique.IAOE;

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
	 * @author smelC
	 */
	public static enum AnimationKind {
		/** Kind corresponding to {@link IAnimation.Breath}. */
		BREATH,
		/** Kind corresponding to {@link IAnimation.Force}. */
		FORCE,
		/** Kind corresponding to {@link IAnimation.Nine}. */
		NINE,
		/** Kind corresponding to {@link IAnimation.Sequence}. */
		SEQUENCE,
		/** Kind corresponding to {@link IAnimation.Slide}. */
		SLIDE,
		/** Kind corresponding to {@link IAnimation.Tint}. */
		TINT,
		/** Kind corresponding to {@link IAnimation.Oriented}. */
		ORIENTED,
	}

	/**
	 * @author smelC
	 */
	public static class Skeleton implements IAnimation {

		protected final Level<?> level;
		protected final AnimationKind kind;
		protected final float duration;

		/**
		 * @param level
		 *            The level where the animation takes place.
		 * @param kind
		 * @param duration
		 *            Can be negative to indicate that a default value must be
		 *            used.
		 */
		public Skeleton(Level<?> level, AnimationKind kind, float duration) {
			this.level = level;
			this.kind = kind;
			this.duration = duration;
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
		public float getDuration() {
			return duration;
		}

	}

	/**
	 * An animation that does multiple animations in sequence.
	 * 
	 * @author smelC
	 */
	public static class Sequence extends Skeleton {

		protected final List<IAnimation> subs;

		protected Sequence(Level<?> level, Collection<? extends IAnimation> subs) {
			super(level, AnimationKind.SEQUENCE, 0f);
			this.subs = new ArrayList<IAnimation>(subs);
		}

		public static final float DEFAULT_NINE_SPARKS_DURATION = 0.15f;

		public static final float DEFAULT_NINE_CIRCLE_DURATION = 0.08f;

		/**
		 * @param level
		 * @param animations
		 *            All these animations must be in {@code level}.
		 */
		public static IAnimation create(Level<?> level, Collection<? extends IAnimation> animations) {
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
				RNG detail, int chance) {
			final List<Tint> subs = Utils.newArrayListWithCapacity(10);

			/* No delay for the first one */
			subs.add(new Tint(level, 0f, center, tinter));
			for (Direction d : Direction.values()) {
				if (d == Direction.NONE)
					continue;
				if (detail.nextInt(chance) == 0) {
					final boolean neg = detail.nextBoolean();
					final int off = detail.nextInt(26);
					final int noise = (neg ? -1 : 1) * off;
					subs.add(new Tint(level, duration, center.translate(d),
							IColor.Impl.whiteify(tinter, 50 + noise)));
				}
			}
			assert subs.size() <= 10;
			return create(level, subs);
		}

		public static IAnimation createNineSparks(Level<?> level, Coord center, IColor tinter, RNG detail,
				int chance) {
			return createNineSparks(level, DEFAULT_NINE_SPARKS_DURATION, center, tinter, detail, chance);
		}

		public static IAnimation createAllNineSparks(Level<?> level, Coord center, IColor tinter,
				RNG detail) {
			return createNineSparks(level, DEFAULT_NINE_SPARKS_DURATION, center, tinter, detail, 1);
		}

		/**
		 * @param duration
		 *            Likely use {@link #DEFAULT_NINE_CIRCLE_DURATION}.
		 * @return An animation that tints nine cells in circle-like sequence.
		 */
		public static IAnimation createNineCircle(Level<?> level, float duration, Coord center,
				IColor tinter) {
			final List<Tint> subs = Utils.newArrayListWithCapacity(10);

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
				subs.add(new Tint(level, duration, center.translate(dir), tinter));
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
				IColor... tinters) {
			final List<Tint> subs = Utils.newArrayListWithCapacity(10);

			/* No delay for the first one */
			subs.add(new Tint(level, 0f, center, detail.getRandomElement(tinters)));
			final Direction[] dirs = Direction.values();
			final Direction[] shuffle = new Direction[dirs.length];
			for (Direction d : detail.shuffle(dirs, shuffle))
				subs.add(new Tint(level, duration, center.translate(d), detail.getRandomElement(tinters)));
			assert subs.size() <= 10;
			return create(level, subs);
		}

		public static IAnimation createTenSparks(Level<?> level, Coord center, RNG detail,
				IColor... tinters) {
			return createTenSparks(level, DEFAULT_NINE_SPARKS_DURATION, center, detail, tinters);
		}

		public int isEmpty() {
			return subs.size();
		}

		public List<IAnimation> getSubs() {
			return Collections.unmodifiableList(subs);
		}
	}

	/**
	 * @author smelC
	 */
	public static class Tint extends Skeleton {

		public final Coord target;
		public final IColor tint;

		/**
		 * @param duration
		 *            Can be negative to indicate that a default value must be
		 *            used.
		 */
		public Tint(Level<?> level, float duration, Coord target, IColor tint) {
			super(level, AnimationKind.TINT, duration);
			this.target = target;
			this.tint = tint;
		}

		/**
		 * @param level
		 * @param target
		 * @param tint
		 * @return A tint with a default duration.
		 */
		public static Tint create(Level<?> level, Coord target, IColor tint) {
			return new Tint(level, -1f, target, tint);
		}

		@Override
		public String toString() {
			return "Tint at " + target;
		}
	}

	/**
	 * @author smelC
	 */
	public static class Oriented extends Skeleton {

		public final IAnimateElement source;
		public final IAnimateElement target;
		public final int strength;

		public Oriented(Level<?> level, float duration, AnimationKind kind, IAnimateElement source,
				IAnimateElement target, int strength) {
			super(level, kind, duration);
			this.source = source;
			this.target = target;
			this.strength = strength;
		}
	}

	/**
	 * The animation of the runic of force. Only created if the monster wasn't
	 * killed by the initial blow.
	 * 
	 * @author smelC
	 */
	public static class Force extends Skeleton {

		/** The element dealing the blow or {@code null} if unapplicable */
		public final IAnimateElement viewer;

		/** The starting position of the attacked monster */
		public final Coord start;

		/** The end-position that the attacked monster reaches. */
		public final Coord end;

		/**
		 * @param duration
		 *            Can be negative to indicate that a default value must be
		 *            used.
		 */
		public Force(Level<?> level, float duration, /* @Nullable */ IAnimateElement viewer, Coord start,
				Coord end) {
			super(level, AnimationKind.FORCE, duration);
			this.viewer = viewer;
			this.start = start;
			this.end = end;
		}

	}

	/**
	 * An animation that tints all nine cells around a center.
	 * 
	 * @author smelC
	 */
	public static class Nine extends Skeleton implements IAOE {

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
		public Nine(Level<?> level, float duration, Coord center, IColor tinter) {
			super(level, AnimationKind.NINE, duration);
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
	 * @author smelC
	 */
	public static final class Breath extends IAnimation.Skeleton {

		public final Map<Integer, List<Coord>> distance2Cells;

		public final IColor color;

		/**
		 * @param level
		 * @param distance2Cells
		 *            A map from the distance of the caster, to the cells
		 *            affected by the breath, at this distance. The caller
		 *            should forget its reference.
		 */
		public Breath(Level<?> level, Map<Integer, List<Coord>> distance2Cells, IColor color) {
			super(level, AnimationKind.BREATH, -1);
			this.distance2Cells = distance2Cells;
			this.color = color;
		}

	}

	/**
	 * @author smelC
	 */
	public static class Slide extends IAnimation.Skeleton {

		public final Coord start;
		public final char sym;
		public final IColor color;
		public final Coord end;

		/**
		 * @param level
		 *            The level where the animation takes place.
		 * @param duration
		 *            Can be negative to indicate that a default value must be
		 *            used.
		 */
		public Slide(Level<?> level, Coord start, char sym, IColor color, Coord end, float duration) {
			super(level, AnimationKind.SLIDE, duration);
			this.start = start;
			this.sym = sym;
			this.color = color;
			this.end = end;
		}

	}
}
