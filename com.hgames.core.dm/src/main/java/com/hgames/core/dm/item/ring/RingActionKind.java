package com.hgames.core.dm.item.ring;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.item.CurseAffectedAction;

/**
 * @author smelC
 */
public enum RingActionKind implements CurseAffectedAction {
	EQUIP, UNEQUIP, DROP;

	@Override
	public boolean forbiddenWhenCursed() {
		switch (this) {
		case DROP:
		case UNEQUIP:
			return true;
		case EQUIP:
			return false;
		}
		throw Utils.newUnmatchedISE(this);
	}
}
