package com.hgames.core.monster;

import com.hgames.core.Colors;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.RingKind;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;

/**
 * @author smelC
 */
// FIXME Move me to Monsters
public enum TotemKind {
	FURY, SPEED, TOUGHNESS;

	public IColor getIColor() {
		switch (this) {
		case FURY:
			return Potion.FURY.getIColor();
		case SPEED:
			return Colors.SPEED;
		case TOUGHNESS:
			return RingKind.TOUGHNESS.getColor();
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public MKind toMKind() {
		switch (this) {
		case FURY:
			return MKind.TOTEM_FURY;
		case SPEED:
			return MKind.TOTEM_SPEED;
		case TOUGHNESS:
			return MKind.TOTEM_TOUGHNESS;
		}
		throw Exceptions.newUnmatchedISE(this);
	}
}
