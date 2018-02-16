package com.hgames.core.effect;

import com.hgames.core.gridelement.IAnimate;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class LastingEffect implements HEffect {

	private final EffectKind kind;

	private static final long serialVersionUID = -5160379748542995365L;

	/**
	 * @param kind
	 */
	public LastingEffect(EffectKind kind) {
		this.kind = kind;
	}

	@Override
	public final boolean shouldTickTurn(IAnimate holder) {
		return true;
	}

	@Override
	public boolean tickTurn(IRNG rng) {
		/* Nothing to do */
		return false;
	}

	@Override
	public boolean shouldBeRemoved() {
		return false;
	}

	@Override
	public EffectKind getEffectKind() {
		return kind;
	}
}
