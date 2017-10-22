package com.hgames.core.monster;

import com.hgames.core.Colors;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;

/**
 * @author smelC
 */
// FIXME Move me to Monsters
public enum TotemKind {
	FURY, REGENERATION, SLOWNESS, SPEED, TOUGHNESS;

	public IColor getIColor() {
		switch (this) {
		case FURY:
			return Colors.TOTEM_FURY;
		case REGENERATION:
			return Colors.LIFE;
		case SLOWNESS:
			return SpellKind.SLOWNESS.getIColor();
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
		case REGENERATION:
			return MKind.TOTEM_REGENERATION;
		case SLOWNESS:
			return MKind.TOTEM_SLOWNESS;
		case SPEED:
			return MKind.TOTEM_SPEED;
		case TOUGHNESS:
			return MKind.TOTEM_TOUGHNESS;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public boolean isPositive() {
		switch (this) {
		case FURY:
		case REGENERATION:
		case SLOWNESS:
		case TOUGHNESS:
			return true;
		case SPEED:
			return false;
		}
		throw Exceptions.newUnmatchedISE(this);
	}
}
