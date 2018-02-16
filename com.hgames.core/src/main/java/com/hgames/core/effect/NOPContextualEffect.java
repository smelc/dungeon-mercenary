package com.hgames.core.effect;

import squidpony.squidmath.IRNG;

/**
 * An instance of {@link ContextualEffect} that isn't affected by time and is
 * never removed automatically; it's all up to the rest of the game to manage
 * it.
 * 
 * @author smelC
 */
public final class NOPContextualEffect extends ContextualEffect {

	/**
	 * @param kind
	 */
	public NOPContextualEffect(EffectKind kind) {
		super(kind);
	}

	private static final long serialVersionUID = 3475289343809453627L;

	@Override
	public boolean tickTurn(IRNG rng) {
		return false;
	}

	@Override
	public boolean shouldBeRemoved() {
		return false;
	}

}
