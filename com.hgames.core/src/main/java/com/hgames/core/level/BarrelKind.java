package com.hgames.core.level;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.fiddle.Fiddled;
import com.hgames.core.gridelement.fiddle.FiddledKind;
import com.hgames.core.item.bomb.Bomb.BombKind;

/**
 * @author smelC
 */
public enum BarrelKind implements Fiddled {
	VANILLA, DYNAMITE, PARALYSIS, POISON;

	@Override
	public FiddledKind getFiddledKind() {
		return FiddledKind.BARREL;
	}

	public boolean isExplosive() {
		return toBombKind() != null;
	}

	/**
	 * @return The corresponding bomb kind, or {@code null} if none.
	 */
	public /* @Nullable */ BombKind toBombKind() {
		switch (this) {
		case DYNAMITE:
			return BombKind.DYNAMITE;
		case PARALYSIS:
			return BombKind.PARALYSIS;
		case POISON:
			return BombKind.POISON;
		case VANILLA:
			return null;
		}
		throw Utils.newUnmatchedISE(this);
	}
}
