package com.hgames.core.dm.animations.statuspanel;

import com.hgames.core.dm.gridelement.IAnimate;

/**
 * @author smelC
 */
public class VampirismAnimation extends StatusPanelAnimation.Skeleton {

	public final int healthBefore;
	public final int healthAfter;

	public VampirismAnimation(IAnimate animate, int healthBefore, int healthAfter) {
		super(animate);
		this.healthBefore = healthBefore;
		this.healthAfter = healthAfter;
	}

	@Override
	public StatusPanelAnimationKind getKind() {
		return StatusPanelAnimationKind.VAMPIRISM;
	}

	@Override
	public String toString() {
		return animate.toString() + "'s health: " + healthBefore + "->" + healthAfter;
	}

}
