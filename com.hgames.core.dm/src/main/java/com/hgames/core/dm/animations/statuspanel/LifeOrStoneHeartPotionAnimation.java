package com.hgames.core.dm.animations.statuspanel;

import com.hgames.core.dm.gridelement.IAnimate;

/**
 * @author smelC
 */
public final class LifeOrStoneHeartPotionAnimation extends StatusPanelAnimation.Skeleton {

	public final int fullHealthBefore;
	public final int fullHealthAfter;
	private final boolean lifeOrStoneHeart;

	public LifeOrStoneHeartPotionAnimation(IAnimate animate, int littleFullHealth, int newFullHealth,
			boolean lifeOrStoneHeart) {
		super(animate);
		this.fullHealthBefore = littleFullHealth;
		this.fullHealthAfter = newFullHealth;
		this.lifeOrStoneHeart = lifeOrStoneHeart;
	}

	@Override
	public final StatusPanelAnimationKind getKind() {
		return lifeOrStoneHeart ? StatusPanelAnimationKind.LIFE_POTION
				: StatusPanelAnimationKind.STONE_HEART_POTION;
	}

	@Override
	public String toString() {
		return animate.toString() + "'s full health: " + fullHealthBefore + "->" + fullHealthAfter;
	}
}
