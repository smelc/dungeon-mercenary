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
	public static class Impl implements IAnimation {

		protected final AnimationKind kind;

		/**
		 * @param kind
		 */
		public Impl(AnimationKind kind) {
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
	public static class OnAnimateElementAnimation extends Impl {

		protected final IAnimateElement target;

		public OnAnimateElementAnimation(AnimationKind kind, IAnimateElement target) {
			super(kind);
			this.target = target;
		}

		public IAnimateElement getTarget() {
			return target;
		}
	}
}
