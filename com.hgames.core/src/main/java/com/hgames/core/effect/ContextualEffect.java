package com.hgames.core.effect;

import com.hgames.rhogue.effect.IEffect;

/**
 * The superclass of {@link EffectCategory#CONTEXTUAL} effects.
 * 
 * @author smelC
 */
public abstract class ContextualEffect implements IEffect {

	protected final EffectKind kind;

	private static final long serialVersionUID = 689374628903798247L;

	protected ContextualEffect(EffectKind kind) {
		this.kind = kind;
	}

	/**
	 * @return The kind of this effect.
	 */
	public EffectKind getKind() {
		return kind;
	}
}
