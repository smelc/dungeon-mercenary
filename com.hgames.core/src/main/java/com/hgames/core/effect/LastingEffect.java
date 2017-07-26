package com.hgames.core.effect;

import com.hgames.rhogue.effect.IEffect;

import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public class LastingEffect implements IEffect {

	private static final long serialVersionUID = -5160379748542995365L;

	public LastingEffect() {
		/* Nothing to do */
	}

	@Override
	public boolean tickTurn(RNG rng) {
		/* Nothing to do */
		return false;
	}

	@Override
	public boolean shouldBeRemoved() {
		return false;
	}

}
