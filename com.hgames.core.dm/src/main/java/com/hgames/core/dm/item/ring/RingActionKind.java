package com.hgames.core.dm.item.ring;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.item.CurseAffectedAction;
import com.hgames.core.dm.item.ItemAction;

/**
 * @author smelC
 */
public enum RingActionKind implements CurseAffectedAction, ItemAction {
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

	@Override
	public boolean forbiddenWhenDead() {
		switch (this) {
		case DROP:
		case EQUIP:
		case UNEQUIP:
			return true;
		}
		throw Utils.newUnmatchedISE(this);
	}

}
