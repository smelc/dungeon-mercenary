package com.hgames.shared;

import com.hgames.shared.gridelement.IAnimateElement;

/**
 * @author Clément Hurlin
 */
public interface IAnimation {

	public AnimationKind getAnimationKind();

	/**
	 * @author Clément Hurlin
	 */
	public static enum AnimationKind {
		QUIETUS;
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
}
