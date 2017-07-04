package com.hgames.core.dm.effect;

import com.hgames.rhogue.effect.IEffect;

/**
 * @author smelC
 */
public class LastingEffect implements IEffect {

	private static final long serialVersionUID = -5160379748542995365L;

	public LastingEffect() {
		/* Nothing to do */
	}

	@Override
	public boolean shouldBeRemoved() {
		return false;
	}

}
