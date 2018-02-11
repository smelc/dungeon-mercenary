package com.hgames.core.ui;

import com.hgames.lib.Exceptions;

/**
 * @author smelC
 *
 */
public enum CommonMenuAction {
	APPLY, DESCRIBE, DROP, EQUIP, UNEQUIP;

	public char getShortcut() {
		switch (this) {
		case APPLY:
			return 'a';
		case DESCRIBE:
			return 'e';
		case DROP:
			return 'd';
		case EQUIP:
			return 'q';
		case UNEQUIP:
			return 'u';
		}
		throw Exceptions.newUnmatchedISE(this);
	}
}