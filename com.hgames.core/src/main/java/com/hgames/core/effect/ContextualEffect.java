package com.hgames.core.effect;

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

	/**
	 * @return The kind of this effect.
	 */
	@Override
	public EffectKind getEffectKind() {
		return kind;
	}
}
