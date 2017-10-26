package com.hgames.core.effect;

import com.hgames.rhogue.effect.IEffect;

/**
 * The concrete instance of {@link IEffect} that I should always use.
 * 
 * @author smelC
 */
public interface HEffect extends IEffect {

	/**
	 * @return The kind of this effect.
	 */
	public EffectKind getEffectKind();

}
