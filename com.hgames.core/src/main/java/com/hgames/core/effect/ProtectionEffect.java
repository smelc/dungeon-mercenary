package com.hgames.core.effect;

import com.hgames.core.Global;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public final class ProtectionEffect implements HEffect {

	/** The damages that this effect can absorb */
	protected int absorb;

	private static final long serialVersionUID = 2362108403589412511L;

	public ProtectionEffect(int absorb) {
		if (absorb <= 0)
			Global.errLog(Tags.GAME,
					"Building a useless instance of " + getClass().getSimpleName() + " (absorb is " + absorb + ")");
		this.absorb = absorb;
	}

	public int getAbsorb() {
		return absorb;
	}

	public void addToAbsorb(int diff) {
		absorb += diff;
	}

	@Override
	public final boolean shouldTickTurn(IAnimate holder) {
		return true;
	}

	@Override
	public boolean tickTurn(IRNG rng) {
		/* Nothing done */
		return false;
	}

	@Override
	public boolean shouldBeRemoved() {
		return absorb <= 0;
	}

	@Override
	public EffectKind getEffectKind() {
		return EffectKind.PROTECTION;
	}

	@Override
	public String toString() {
		return String.valueOf(absorb);
	}
}
