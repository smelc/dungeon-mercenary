package com.hgames.shared;

import com.hgames.shared.gridelement.IAnimateElement;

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
		FORCE, QUIETUS;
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
}
