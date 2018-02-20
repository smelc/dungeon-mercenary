package com.hgames.core.gridelement.npc;

import com.hgames.lib.Exceptions;

/**
 * @author smelC
 */
public enum Gods {
	/** A god of death */
	KRAKOLITH,
	/** A goddess of antimagic */
	RUTHBAGA;

	public String present() {
		switch (this) {
		case KRAKOLITH:
			return "Krakolith";
		case RUTHBAGA:
			return "Ruthbaga";
		}
		throw Exceptions.newUnmatchedISE(this);
	}
}
