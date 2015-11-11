package com.hgames.shared;

import java.util.ArrayList;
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
		/** Kind corresponding to {@link IAnimation.Standard}. */
		QUIETUS,
		/** Kind corresponding to {@link IAnimation.Nine}. */
		NINE;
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
