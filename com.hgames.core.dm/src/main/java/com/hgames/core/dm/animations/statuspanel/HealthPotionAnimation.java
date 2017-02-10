package com.hgames.core.dm.animations.statuspanel;

import com.hgames.core.dm.gridelement.IAnimate;

/**
 * @author smelC
 */
public final class HealthPotionAnimation extends StatusPanelAnimation.Skeleton {

	public final int healthBefore;
	public final int healthAfter;

	public HealthPotionAnimation(IAnimate animate, int healthBefore, int healthAfter) {
		super(animate);
		this.healthBefore = healthBefore;
		this.healthAfter = healthAfter;
	}

	@Override
	public final StatusPanelAnimationKind getKind() {
		return StatusPanelAnimationKind.HEALTH_POTION;
	}

	@Override
	public String toString() {
		return animate.toString() + "'s health: " + healthBefore + "->" + healthAfter;
	}

}
