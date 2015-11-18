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

/**
 * @author Clément Hurlin
 */
public interface IAnimation {

	public AnimationKind getAnimationKind();

	/**
	 * @author Clément Hurlin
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
		/** Kind corresponding to {@link IAnimation.Standard}. */
		QUIETUS,
	}

	/**
	 * @author Clément Hurlin
	 */
	public static class Skeleton implements IAnimation {

		protected final AnimationKind kind;

		/**
		 * @param kind
		 */
		public Skeleton(AnimationKind kind) {
			this.kind = kind;
		}

		@Override
		public final AnimationKind getAnimationKind() {
			return kind;
		}

	}

	/**
	 * An animation that does multiple animations in sequence.
	 * 
	 * @author Clément Hurlin
	 */
	public static class Sequence extends Skeleton {

		protected final List<IAnimation> subs;

		protected Sequence(Collection<? extends IAnimation> subs) {
			super(AnimationKind.SEQUENCE);
			this.subs = new ArrayList<IAnimation>(subs);
		}

		public int isEmpty() {
			return subs.size();
		}

		public List<IAnimation> getSubs() {
			return Collections.unmodifiableList(subs);
		}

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
	}

	/**
	 * @author Clément Hurlin
	 */
	public static class Tint extends Skeleton {

		public final Coord target;
		public final IColor tint;

		public Tint(Coord target, IColor tint) {
			super(AnimationKind.TINT);
			this.target = target;
			this.tint = tint;
		}
	}

	/**
	 * @author Clément Hurlin
	 */
	public static class Standard extends Skeleton {

		public final IAnimateElement source;
		public final IAnimateElement target;
		public final int strength;

		public Standard(AnimationKind kind, IAnimateElement source, IAnimateElement target, int strength) {
			super(kind);
			this.source = source;
			this.target = target;
			this.strength = strength;
		}
	}

	/**
	 * The animation of the runic of force. Only created if the monster wasn't
	 * killed by the initial blow.
	 * 
	 * @author Clément Hurlin
	 */
	public static class Force extends Skeleton {

		/** The element dealing the blow */
		public final IAnimateElement source;

		/** The starting position of the attacked monster */
		public final Coord start;

		/** The end-position that the attacked monster reaches. */
		public final Coord end;

		public Force(IAnimateElement source, IAnimateElement attacked, Coord end) {
			super(AnimationKind.FORCE);
			this.source = source;
			this.start = attacked.toCoord();
			this.end = end;
		}

	}

	/**
	 * An animation that tints all nine cells around a center.
	 * 
	 * @author Clément Hurlin
	 */
	public static class Nine extends Skeleton implements IAOE {

		public final Coord center;

		public final IColor tinter;

		public Nine(Coord center, IColor tinter) {
			super(AnimationKind.NINE);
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
