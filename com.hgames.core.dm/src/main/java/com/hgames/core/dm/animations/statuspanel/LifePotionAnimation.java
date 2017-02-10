package com.hgames.core.dm.animations.statuspanel;

import com.hgames.core.dm.gridelement.IAnimate;

/**
 * @author smelC
 */
public final class LifePotionAnimation extends StatusPanelAnimation.Skeleton {

	public final int fullHealthBefore;
	public final int fullHealthAfter;

	public LifePotionAnimation(IAnimate animate, int littleFullHealth, int newFullHealth) {
		super(animate);
		this.fullHealthBefore = littleFullHealth;
		this.fullHealthAfter = newFullHealth;
	}

	@Override
	public final StatusPanelAnimationKind getKind() {
		return StatusPanelAnimationKind.LIFE_POTION;
	}

	@Override
	public String toString() {
		return animate.toString() + "'s full health: " + fullHealthBefore + "->" + fullHealthAfter;
	}
}
