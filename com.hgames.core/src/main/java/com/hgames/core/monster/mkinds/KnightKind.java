package com.hgames.core.monster.mkinds;

import com.hgames.core.monster.MKind;
import com.hgames.lib.Exceptions;

/**
 * @author smelC
 */
public enum KnightKind {
	BLUE, VANILLA;

	public MKind toMKind() {
		switch (this) {
		case BLUE:
			return MKind.KNIGHT_BLUE;
		case VANILLA:
			return MKind.KNIGHT;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

}
