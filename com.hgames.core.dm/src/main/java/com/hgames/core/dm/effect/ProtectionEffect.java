package com.hgames.core.dm.effect;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.rhogue.effect.IEffect;

/**
 * @author smelC
 */
public final class ProtectionEffect implements IEffect<TemporaryEffectKind> {

	/** The damages that this effect can absorb */
	protected int absorb;

	private static final long serialVersionUID = 2362108403589412511L;

	public ProtectionEffect(int absorb) {
		if (absorb <= 0)
			Global.errLog(Tags.GAME, "Building a useless instance of " + getClass().getSimpleName()
					+ " (absorb is " + absorb + ")");
		this.absorb = absorb;
	}

	public int getAbsorb() {
		return absorb;
	}

	public void addToAbsorb(int diff) {
		absorb += diff;
	}

	@Override
	public boolean shouldBeRemoved() {
		return absorb <= 0;
	}

	@Override
	public TemporaryEffectKind getKind() {
		return TemporaryEffectKind.PROTECTION;
	}

	@Override
	public String toString() {
		return String.valueOf(absorb);
	}
}
