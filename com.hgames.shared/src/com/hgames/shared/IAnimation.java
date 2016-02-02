package com.hgames.shared;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.technique.IAOE;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public interface IAnimation {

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
		/** Kind corresponding to {@link IAnimation.Force}. */
		FORCE,
		/** Kind corresponding to {@link IAnimation.Nine}. */
		NINE,
		/** Kind corresponding to {@link IAnimation.Sequence}. */
		SEQUENCE,
		/** Kind corresponding to {@link IAnimation.Tint}. */
		TINT,
		/** Kind corresponding to {@link IAnimation.Oriented}. */
		ORIENTED,
	}

	/**
	 * @author smelC
	 */
	public static class Skeleton implements IAnimation {

		protected final AnimationKind kind;
		protected final float duration;

		/**
		 * @param kind
		 * @param duration
		 *            Can be negative to indicate that a default value must be
		 *            used.
		 */
		public Skeleton(AnimationKind kind, float duration) {
			this.kind = kind;
			this.duration = duration;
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

		protected Sequence(Collection<? extends IAnimation> subs) {
			super(AnimationKind.SEQUENCE, 0f);
			this.subs = new ArrayList<IAnimation>(subs);
		}

		public static final float DEFAULT_NINE_SPARKS_DURATION = 0.15f;

		public static IAnimation create(Collection<? extends IAnimation> animations) {
			switch (animations.size()) {
			case 0:
				return new Sequence(Collections.<IAnimation> emptyList());
			case 1:
				return animations.iterator().next();
			default:
				return new IAnimation.Sequence(animations);
			}
		}

		/**
		 * @param duration
		 * @return An animation that tints the center of nine cells, and
		 *         randomly tint members of the nine cells around this center.
		 */
		public static IAnimation createNineSparks(float duration, Coord center, IColor tinter, RNG detail,
				int chance) {
			final List<Tint> subs = Utils.newArrayListWithCapacity(10);

			/* No delay for the first one */
			subs.add(new Tint(0f, center, tinter));
			for (Direction d : Direction.values()) {
				if (d == Direction.NONE)
					continue;
				if (detail.nextInt(chance) == 0) {
					final boolean neg = detail.nextBoolean();
					final int off = detail.nextInt(26);
					final int noise = (neg ? -1 : 1) * off;
					subs.add(new Tint(duration, center.translate(d),
							IColor.Impl.whiteify(tinter, 50 + noise)));
				}
			}
			assert subs.size() <= 10;
			return create(subs);
		}

		public static IAnimation createNineSparks(Coord center, IColor tinter, RNG detail, int chance) {
			return createNineSparks(DEFAULT_NINE_SPARKS_DURATION, center, tinter, detail, chance);
		}

		/**
		 * @param duration
		 * @param center
		 * @param detail
		 * @param tinters
		 * @return An animation that color all ten spells at {@code center},
		 *         using the given tinters.
		 */
		public static IAnimation createTenSparks(float duration, Coord center, RNG detail,
				IColor... tinters) {
			final List<Tint> subs = Utils.newArrayListWithCapacity(10);

			/* No delay for the first one */
			subs.add(new Tint(0f, center, detail.getRandomElement(tinters)));
			final Direction[] dirs = Direction.values();
			final Direction[] shuffle = new Direction[dirs.length];
			for (Direction d : detail.shuffle(dirs, shuffle))
				subs.add(new Tint(duration, center.translate(d), detail.getRandomElement(tinters)));
			assert subs.size() <= 10;
			return create(subs);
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

		public Tint(float duration, Coord target, IColor tint) {
			super(AnimationKind.TINT, duration);
			this.target = target;
			this.tint = tint;
		}
	}

	/**
	 * @author smelC
	 */
	public static class Oriented extends Skeleton {

		public final IAnimateElement source;
		public final IAnimateElement target;
		public final int strength;

		public Oriented(float duration, AnimationKind kind, IAnimateElement source, IAnimateElement target,
				int strength) {
			super(kind, duration);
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

		/** The element dealing the blow */
		public final IAnimateElement source;

		/** The starting position of the attacked monster */
		public final Coord start;

		/** The end-position that the attacked monster reaches. */
		public final Coord end;

		public Force(float duration, IAnimateElement source, IAnimateElement attacked, Coord end) {
			super(AnimationKind.FORCE, duration);
			this.source = source;
			this.start = attacked.toCoord();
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

		public Nine(float duration, Coord center, IColor tinter) {
			super(AnimationKind.NINE, duration);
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

}
