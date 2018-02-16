package com.hgames.core.effect;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.rhogue.effect.IEffect;

import squidpony.squidmath.IRNG;

/**
 * The concrete instance of {@link IEffect} that I should always use.
 * 
 * @author smelC
 */
public interface HEffect extends IEffect {

	/**
	 * @param holder
	 *            The animate to which this effect applies.
	 * @return Whether {@link #tickTurn(IRNG)} should be called.
	 */
	public boolean shouldTickTurn(IAnimate holder);

	/**
	 * @return The kind of this effect.
	 */
	public EffectKind getEffectKind();

}
