package com.hgames.core.dm.animations.statuspanel;

import com.hgames.core.dm.gridelement.IAnimate;

/**
 * @author smelC
 */
public interface StatusPanelAnimation {

	public IAnimate getAnimate();

	public StatusPanelAnimationKind getKind();

	/**
	 * @author smelC
	 */
	public static enum StatusPanelAnimationKind {
		/** The kind corresponding to {@link HealthPotionAnimation}. */
		HEALTH_POTION,
		/**
		 * The kind corresponding to {@link LifeOrStoneHeartPotionAnimation}.
		 */
		LIFE_POTION,
		/**
		 * The kind corresponding to {@link LifeOrStoneHeartPotionAnimation}.
		 */
		STONE_HEART_POTION,
		/** The kind corresponding to {@link VampirismAnimation}. */
		VAMPIRISM,
	}

	/**
	 * @author smelC
	 */
	abstract class Skeleton implements StatusPanelAnimation {

		protected final IAnimate animate;

		protected Skeleton(IAnimate animate) {
			this.animate = animate;
		}

		@Override
		public IAnimate getAnimate() {
			return animate;
		}

		@Override
		public String toString() {
			return getClass().getSimpleName() + " " + StatusPanelAnimation.class.getSimpleName() + " for "
					+ animate;
		}
	}

}
