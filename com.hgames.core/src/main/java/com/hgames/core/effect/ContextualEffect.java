package com.hgames.core.effect;

import com.hgames.core.gridelement.IAnimate;

/**
 * The superclass of {@link EffectCategory#CONTEXTUAL} effects.
 * 
 * @author smelC
 */
public abstract class ContextualEffect implements HEffect {

	protected final EffectKind kind;

	private static final long serialVersionUID = 689374628903798247L;

	protected ContextualEffect(EffectKind kind) {
		this.kind = kind;
	}

	@Override
	public final boolean shouldTickTurn(IAnimate holder) {
		return true;
	}

	/**
	 * @return The kind of this effect.
	 */
	@Override
	public EffectKind getEffectKind() {
		return kind;
	}
}
