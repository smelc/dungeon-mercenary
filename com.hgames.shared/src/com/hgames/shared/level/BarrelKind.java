package com.hgames.shared.level;

import com.hgames.shared.Utils;
import com.hgames.shared.item.Bomb.BombKind;

/**
 * @author smelC
 */
public enum BarrelKind {
	VANILLA, DYNAMITE, PARALYSIS, POISON;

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

	public boolean isExplosive() {
		return toBombKind() != null;
	}
}
