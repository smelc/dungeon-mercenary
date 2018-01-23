package com.hgames.core.item.ring;

import com.hgames.core.item.CurseAffectedAction;
import com.hgames.core.item.ItemAction;
import com.hgames.lib.Exceptions;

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
		throw Exceptions.newUnmatchedISE(this);
	}

	@Override
	public boolean forbiddenWhenDead() {
		switch (this) {
		case DROP:
		case EQUIP:
		case UNEQUIP:
			return true;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	@Override
	public boolean forbiddenWhenParalysed() {
		switch (this) {
		case DROP:
		case EQUIP:
		case UNEQUIP:
			return true;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

}
